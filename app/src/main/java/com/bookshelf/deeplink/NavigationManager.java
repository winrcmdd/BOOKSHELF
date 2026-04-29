package com.bookshelf.deeplink;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Практична 5: Deep Links — менеджер навігаційного стеку.
 *
 * NavigationManager — singleton, що централізовано зберігає поточний маршрут
 * та управляє навігаційним стеком (back stack) застосунку.
 *
 * Вимоги:
 * - Переходи між екранами не дублюють один і той самий екран у стеку
 * - Deep link ззовні скидає поточний стек і відкриває цільовий екран
 * - Кнопка «Назад» завжди веде туди, де очікує користувач
 * - Поточний маршрут доступний через LiveData для реактивного оновлення UI
 */
public class NavigationManager {

    private static final String TAG = "NavigationManager";

    /** Singleton-інстанс */
    private static NavigationManager instance;

    /** Поточний маршрут (LiveData для реактивного оновлення UI) */
    private final MutableLiveData<Destination> currentRoute = new MutableLiveData<>();

    /** Навігаційний стек (back stack) */
    private final Deque<Destination> backStack = new ArrayDeque<>();

    /** Максимальний розмір стеку для запобігання витоку пам'яті */
    private static final int MAX_STACK_SIZE = 20;

    /** Pending deep link — зберігається, якщо користувач не авторизований */
    private String pendingDeepLink;

    /**
     * Приватний конструктор (singleton).
     */
    public NavigationManager() {
        // Початковий маршрут — HOME
        currentRoute.setValue(Destination.HOME);
    }

    /**
     * Отримати singleton-інстанс NavigationManager.
     *
     * @return єдиний інстанс NavigationManager
     */
    public static synchronized NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    /**
     * Скинути singleton (для тестування).
     */
    public static synchronized void resetInstance() {
        instance = null;
    }

    /**
     * Виконати навігацію до вказаного маршруту.
     * Якщо маршрут вже на вершині стеку — дублювання не відбувається.
     *
     * @param destination цільовий маршрут
     */
    public void navigateTo(Destination destination) {
        if (destination == null) {
            Log.w(TAG, "navigateTo: destination is null, ігнорується");
            return;
        }

        // Перевіряємо, чи маршрут вже на вершині стеку (запобігаємо дублюванню)
        Destination current = currentRoute.getValue();
        if (current != null && current == destination && areParamsEqual(current, destination)) {
            Log.d(TAG, "navigateTo: маршрут вже активний, ігнорується: " + destination);
            return;
        }

        // Додаємо поточний маршрут у back stack (якщо він існує)
        if (current != null) {
            backStack.push(current);
            // Обмежуємо розмір стеку
            while (backStack.size() > MAX_STACK_SIZE) {
                backStack.removeLast();
            }
        }

        // Встановлюємо новий маршрут
        currentRoute.setValue(destination);
        Log.d(TAG, "navigateTo: перехід до " + destination + ", стек: " + backStack.size());
    }

    /**
     * Навігація за deep link ззовні — скидає стек і відкриває цільовий екран.
     * Це забезпечує чистий back stack без «сміттєвих» проміжних екранів.
     *
     * @param destination цільовий маршрут від deep link
     */
    public void navigateFromDeepLink(Destination destination) {
        if (destination == null) {
            Log.w(TAG, "navigateFromDeepLink: destination is null, ігнорується");
            return;
        }

        Log.d(TAG, "navigateFromDeepLink: скидання стеку, перехід до " + destination);

        // Скидаємо весь стек
        backStack.clear();

        // Додаємо HOME як базовий маршрут (щоб кнопка «Назад» вела на головний екран)
        if (destination != Destination.HOME) {
            backStack.push(Destination.HOME);
        }

        // Встановлюємо цільовий маршрут
        currentRoute.setValue(destination);
    }

    /**
     * Повернутись назад (кнопка «Назад»).
     *
     * @return true, якщо навігація назад відбулась; false, якщо стек порожній
     */
    public boolean goBack() {
        if (backStack.isEmpty()) {
            Log.d(TAG, "goBack: стек порожній, повертаємо false");
            return false;
        }

        Destination previous = backStack.pop();
        currentRoute.setValue(previous);
        Log.d(TAG, "goBack: повернення до " + previous + ", стек: " + backStack.size());
        return true;
    }

    /**
     * Отримати поточний маршрут як LiveData (для реактивного оновлення UI).
     *
     * @return LiveData з поточним маршрутом
     */
    public LiveData<Destination> getCurrentRoute() {
        return currentRoute;
    }

    /**
     * Отримати поточний маршрут (значення).
     *
     * @return поточний Destination або null
     */
    public Destination getCurrentDestination() {
        return currentRoute.getValue();
    }

    /**
     * Отримати розмір back stack.
     *
     * @return кількість маршрутів у стеку
     */
    public int getBackStackSize() {
        return backStack.size();
    }

    /**
     * Перевірити, чи back stack порожній.
     *
     * @return true, якщо стек порожній
     */
    public boolean isBackStackEmpty() {
        return backStack.isEmpty();
    }

    /**
     * Скинути навігаційний стан (для тестування або при logout).
     */
    public void reset() {
        backStack.clear();
        currentRoute.setValue(Destination.HOME);
        pendingDeepLink = null;
        Log.d(TAG, "reset: навігаційний стан скинуто");
    }

    /**
     * Зберегти pending deep link (якщо користувач не авторизований).
     *
     * @param url URL, що потрібно обробити після авторизації
     */
    public void setPendingDeepLink(String url) {
        this.pendingDeepLink = url;
        Log.d(TAG, "setPendingDeepLink: збережено " + url);
    }

    /**
     * Отримати та очистити pending deep link.
     *
     * @return збережений URL або null
     */
    public String consumePendingDeepLink() {
        String url = pendingDeepLink;
        pendingDeepLink = null;
        return url;
    }

    /**
     * Перевірити, чи є pending deep link.
     *
     * @return true, якщо є збережений deep link
     */
    public boolean hasPendingDeepLink() {
        return pendingDeepLink != null;
    }

    /**
     * Порівняти параметри двох маршрутів одного типу.
     */
    private boolean areParamsEqual(Destination a, Destination b) {
        if (a == null || b == null) return false;
        if (a != b) return false; // різні enum-значення

        switch (a) {
            case DETAIL:
                return objectsEqual(a.getId(), b.getId());
            case CATALOG:
                return objectsEqual(a.getFilter(), b.getFilter());
            case INVITE:
                return objectsEqual(a.getToken(), b.getToken());
            default:
                return true;
        }
    }

    private boolean objectsEqual(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }
}
