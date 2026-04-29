package com.bookshelf;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bookshelf.deeplink.DeepLinkRouter;
import com.bookshelf.deeplink.Destination;
import com.bookshelf.deeplink.NavigationManager;
import com.bookshelf.fragments.AuthorsFragment;
import com.bookshelf.fragments.BooksFragment;
import com.bookshelf.fragments.ProfileFragment;
import com.bookshelf.fragments.SearchFragment;
import com.bookshelf.fragments.StatisticsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Головна активність застосунку BookShelf.
 *
 * Містить нижню панель навігації з п'ятьма вкладками:
 * - Книги (BooksFragment) — список книг + WebSocket-статус
 * - Пошук (SearchFragment) — пошук книг за назвою/автором (Практична 3)
 * - Статистика (StatisticsFragment) — статистика + WS-лог (Практична 3)
 * - Автори (AuthorsFragment) — список авторів
 * - Профіль (ProfileFragment) — профіль користувача
 *
 * Практична 5: Інтеграція з DeepLinkRouter.
 * - Холодний старт: обробка Intent в onCreate
 * - Теплий старт: обробка Intent в onNewIntent
 * - Стан навігації через LiveData (NavigationManager)
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private DeepLinkRouter deepLinkRouter;
    private NavigationManager navigationManager;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ініціалізуємо навігаційний менеджер та DeepLinkRouter (Практична 5)
        navigationManager = NavigationManager.getInstance();
        deepLinkRouter = new DeepLinkRouter(navigationManager);

        bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_books) {
                selectedFragment = new BooksFragment();
            } else if (itemId == R.id.nav_search) {
                selectedFragment = new SearchFragment();
            } else if (itemId == R.id.nav_statistics) {
                selectedFragment = new StatisticsFragment();
            } else if (itemId == R.id.nav_authors) {
                selectedFragment = new AuthorsFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_books);
        }

        // Практична 5: Підписуємось на зміни маршруту через LiveData
        navigationManager.getCurrentRoute().observe(this, destination -> {
            if (destination != null) {
                updateBottomNavForDestination(destination);
            }
        });

        // Практична 5: Холодний старт — обробка deep link з Intent
        handleDeepLinkIntent(getIntent());

        // Практична 5: Обробка extras від DebugDeepLinkActivity
        handleNavigationExtras(getIntent());
    }

    /**
     * Практична 5: Обробка додаткових параметрів навігації з Intent.
     * Використовується коли DebugDeepLinkActivity передає navigate_to або catalog_filter.
     */
    private void handleNavigationExtras(Intent intent) {
        if (intent == null) return;

        String navigateTo = intent.getStringExtra("navigate_to");
        if ("notifications".equals(navigateTo)) {
            bottomNav.setSelectedItemId(R.id.nav_profile);
            Toast.makeText(this, "Сповіщення", Toast.LENGTH_SHORT).show();
            // Очищаємо extra щоб не спрацювало повторно
            intent.removeExtra("navigate_to");
        }

        String catalogFilter = intent.getStringExtra("catalog_filter");
        if (catalogFilter != null) {
            bottomNav.setSelectedItemId(R.id.nav_books);
            Toast.makeText(this, "Каталог: фільтр '" + catalogFilter + "'",
                    Toast.LENGTH_SHORT).show();
            intent.removeExtra("catalog_filter");
        }
    }

    /**
     * Практична 5: Теплий старт — обробка deep link при повторному відкритті.
     * Викликається, коли застосунок вже у фоні і отримує новий Intent.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleDeepLinkIntent(intent);
    }

    /**
     * Практична 5: Обробка Intent з deep link URL.
     * Підтримує як кастомну схему (bookshelf://), так і HTTPS (https://bookshelf.com/).
     */
    private void handleDeepLinkIntent(Intent intent) {
        if (intent == null) return;

        Uri data = intent.getData();
        if (data != null) {
            String url = data.toString();
            Log.d(TAG, "handleDeepLinkIntent: отримано deep link: " + url);

            // Парсимо URL
            Destination destination = deepLinkRouter.parseURL(url);
            if (destination != null) {
                // Скидаємо стек і навігуємо (deep link ззовні)
                navigationManager.navigateFromDeepLink(destination);

                // Виконуємо навігацію до відповідного екрану
                navigateToDestination(destination);
            } else {
                Log.w(TAG, "handleDeepLinkIntent: URL не розпізнаний: " + url);
            }
        }
    }

    /**
     * Практична 5: Навігація до конкретного екрану за Destination.
     */
    private void navigateToDestination(Destination destination) {
        switch (destination) {
            case HOME:
                bottomNav.setSelectedItemId(R.id.nav_books);
                break;

            case DETAIL:
                // Відкриваємо BookDetailActivity з ID книги
                if (destination.getId() != null) {
                    try {
                        int bookId = Integer.parseInt(destination.getId());
                        Intent detailIntent = new Intent(this, BookDetailActivity.class);
                        detailIntent.putExtra("book_id", bookId);
                        startActivity(detailIntent);
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "navigateToDestination: невірний ID книги: " + destination.getId());
                    }
                }
                break;

            case CATALOG:
                // Переходимо на вкладку "Книги" (з фільтром, якщо є)
                bottomNav.setSelectedItemId(R.id.nav_books);
                if (destination.getFilter() != null) {
                    Toast.makeText(this, "Каталог: фільтр '" + destination.getFilter() + "'",
                            Toast.LENGTH_SHORT).show();
                }
                break;

            case INVITE:
                // Відкриваємо InviteActivity з токеном
                if (destination.getToken() != null) {
                    Intent inviteIntent = new Intent(this, InviteActivity.class);
                    inviteIntent.putExtra(InviteActivity.EXTRA_TOKEN, destination.getToken());
                    startActivity(inviteIntent);
                }
                break;

            case NOTIFICATIONS:
                // Переходимо на вкладку "Профіль" (сповіщення)
                bottomNav.setSelectedItemId(R.id.nav_profile);
                Toast.makeText(this, "Сповіщення", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    /**
     * Практична 5: Оновлення підсвічування bottom navigation
     * відповідно до поточного маршруту.
     */
    private void updateBottomNavForDestination(Destination destination) {
        if (bottomNav == null) return;

        switch (destination) {
            case HOME:
            case DETAIL:
            case CATALOG:
                // Книги / деталі / каталог → вкладка "Книги"
                if (bottomNav.getSelectedItemId() != R.id.nav_books) {
                    bottomNav.setSelectedItemId(R.id.nav_books);
                }
                break;

            case NOTIFICATIONS:
                // Сповіщення → вкладка "Профіль"
                if (bottomNav.getSelectedItemId() != R.id.nav_profile) {
                    bottomNav.setSelectedItemId(R.id.nav_profile);
                }
                break;

            default:
                break;
        }
    }
}
