package com.bookshelf;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.deeplink.DeepLinkRouter;
import com.bookshelf.deeplink.Destination;
import com.bookshelf.deeplink.MockDeepLinkRouter;
import com.bookshelf.deeplink.NavigationManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Практична 5: Deep Links — Debug Screen.
 *
 * Екран розробника для ручного тестування deep links.
 * Текстове поле для введення URL та кнопка "Відкрити".
 * Швидкі посилання (chips) для типових маршрутів.
 * Лог навігації для відстеження переходів.
 *
 * Використовує MockDeepLinkRouter для обробки введених URL.
 */
public class DebugDeepLinkActivity extends AppCompatActivity {

    private MockDeepLinkRouter mockRouter;
    private TextView tvResult;
    private TextView tvNavLog;
    private StringBuilder navLog = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_debug_deeplink);

        // Toolbar — кнопка "назад"
        MaterialToolbar toolbar = findViewById(R.id.toolbar_debug);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Ініціалізуємо MockDeepLinkRouter
        NavigationManager navManager = NavigationManager.getInstance();
        DeepLinkRouter realRouter = new DeepLinkRouter(navManager);
        mockRouter = new MockDeepLinkRouter(realRouter);

        // UI елементи
        TextInputEditText etUrl = findViewById(R.id.et_debug_url);
        MaterialButton btnOpen = findViewById(R.id.btn_debug_open);
        tvResult = findViewById(R.id.tv_debug_result);
        tvNavLog = findViewById(R.id.tv_debug_nav_log);

        // Кнопка "Відкрити" — обробляє введений URL
        btnOpen.setOnClickListener(v -> {
            String url = etUrl.getText() != null ? etUrl.getText().toString().trim() : "";
            if (url.isEmpty()) {
                Toast.makeText(this, getString(R.string.debug_empty_url), Toast.LENGTH_SHORT).show();
                return;
            }
            processUrl(url);
        });

        // Швидкі посилання (з реальними ID книг з бази: 1-6)
        setupQuickLink(R.id.btn_quick_home, "bookshelf://home", etUrl);
        setupQuickLink(R.id.btn_quick_detail, "bookshelf://books/1", etUrl);
        setupQuickLink(R.id.btn_quick_catalog, "bookshelf://catalog?filter=new", etUrl);
        setupQuickLink(R.id.btn_quick_invite, "bookshelf://invite/TEST123", etUrl);
        setupQuickLink(R.id.btn_quick_notifications, "bookshelf://notifications", etUrl);
        setupQuickLink(R.id.btn_quick_https, "https://bookshelf.com/books/2", etUrl);

        // Підписуємось на зміни маршруту
        navManager.getCurrentRoute().observe(this, destination -> {
            if (destination != null) {
                navLog.append("-> ").append(destination.toString()).append("\n");
                tvNavLog.setText(navLog.toString());
            }
        });
    }

    /**
     * Обробити URL через MockDeepLinkRouter.
     * Спочатку парсить URL, зберігає параметри, потім виконує навігацію.
     */
    private void processUrl(String url) {
        // Парсимо URL і ОДРАЗУ зберігаємо параметри (бо enum — сінглтон)
        Destination destination = mockRouter.parseURL(url);

        // Зберігаємо параметри до того як handleManualInput їх перезапише
        String savedId = null;
        String savedFilter = null;
        String savedToken = null;

        if (destination != null) {
            savedId = destination.getId();
            savedFilter = destination.getFilter();
            savedToken = destination.getToken();

            tvResult.setText("OK: " + destination.toString());
            tvResult.setTextColor(getResources().getColor(R.color.green));
        } else {
            tvResult.setText("FAIL: URL не розпізнаний");
            tvResult.setTextColor(getResources().getColor(R.color.red));
        }

        // Обробляємо через MockDeepLinkRouter (з навігацією в NavigationManager)
        mockRouter.handleManualInput(url);

        // Додаємо в лог
        navLog.append("[").append(url).append("] ");

        if (destination != null) {
            navLog.append("-> ").append(destination.name());
            if (savedId != null) navLog.append("(id=").append(savedId).append(")");
            if (savedFilter != null) navLog.append("(filter=").append(savedFilter).append(")");
            if (savedToken != null) navLog.append("(token=").append(savedToken).append(")");
            navLog.append("\n");

            // Навігація за маршрутом з збереженими параметрами
            switch (destination) {
                case DETAIL:
                    if (savedId != null) {
                        try {
                            int bookId = Integer.parseInt(savedId);
                            Intent detailIntent = new Intent(this, BookDetailActivity.class);
                            detailIntent.putExtra("book_id", bookId);
                            startActivity(detailIntent);
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Невірний ID книги: " + savedId,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;

                case INVITE:
                    if (savedToken != null) {
                        Intent inviteIntent = new Intent(this, InviteActivity.class);
                        inviteIntent.putExtra(InviteActivity.EXTRA_TOKEN, savedToken);
                        startActivity(inviteIntent);
                    }
                    break;

                case HOME:
                    Toast.makeText(this, "Навігація: Головна (Книги)", Toast.LENGTH_SHORT).show();
                    Intent homeIntent = new Intent(this, MainActivity.class);
                    homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(homeIntent);
                    break;

                case CATALOG:
                    String msg = savedFilter != null
                            ? "Навігація: Каталог (фільтр: " + savedFilter + ")"
                            : "Навігація: Каталог";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    Intent catalogIntent = new Intent(this, MainActivity.class);
                    catalogIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    if (savedFilter != null) {
                        catalogIntent.putExtra("catalog_filter", savedFilter);
                    }
                    startActivity(catalogIntent);
                    break;

                case NOTIFICATIONS:
                    Toast.makeText(this, "Навігація: Сповіщення", Toast.LENGTH_SHORT).show();
                    Intent notifIntent = new Intent(this, MainActivity.class);
                    notifIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    notifIntent.putExtra("navigate_to", "notifications");
                    startActivity(notifIntent);
                    break;
            }
        } else {
            navLog.append("-> [ігноровано]\n");
        }

        tvNavLog.setText(navLog.toString());
    }

    /**
     * Налаштувати кнопку швидкого посилання.
     */
    private void setupQuickLink(int buttonId, String url, TextInputEditText etUrl) {
        MaterialButton btn = findViewById(buttonId);
        btn.setOnClickListener(v -> {
            etUrl.setText(url);
            processUrl(url);
        });
    }
}
