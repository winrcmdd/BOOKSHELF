package com.bookshelf.deeplink;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Практична 5: Deep Links — заглушка для тестування deep link навігації.
 *
 * MockDeepLinkRouter дозволяє тестувати навігацію без реальних зовнішніх посилань.
 * Використовується на Debug Screen (DebugDeepLinkActivity), де користувач
 * вводить URL у текстове поле і натискає "Відкрити".
 *
 * Також записує історію всіх оброблених URL для тестування.
 */
public class MockDeepLinkRouter {

    private static final String TAG = "MockDeepLinkRouter";

    /** Реальний DeepLinkRouter, якому делегуються виклики */
    private final DeepLinkRouter realRouter;

    /** Історія оброблених URL (для тестування) */
    private final List<String> handledUrls = new ArrayList<>();

    /** Історія навігацій (для тестування) */
    private final List<Destination> navigatedDestinations = new ArrayList<>();

    /** Прапорець: чи був викликаний handle */
    private boolean handleCalled = false;

    /** Прапорець: чи був викликаний navigate */
    private boolean navigateCalled = false;

    /** Останній оброблений URL */
    private String lastHandledUrl;

    /** Останній маршрут навігації */
    private Destination lastNavigatedDestination;

    /**
     * Створює MockDeepLinkRouter з прив'язкою до реального роутера.
     *
     * @param realRouter реальний DeepLinkRouter для делегування
     */
    public MockDeepLinkRouter(DeepLinkRouter realRouter) {
        this.realRouter = realRouter;
    }

    /**
     * Обробити URL, введений користувачем у текстовому полі.
     * Делегує виклик реальному DeepLinkRouter.handle().
     *
     * @param url URL-рядок від користувача
     */
    public void handleManualInput(String url) {
        Log.d(TAG, "handleManualInput: " + url);
        handleCalled = true;
        lastHandledUrl = url;
        handledUrls.add(url);

        // Делегуємо реальному роутеру
        Destination destination = realRouter.parseURL(url);
        if (destination != null) {
            navigateCalled = true;
            lastNavigatedDestination = destination;
            navigatedDestinations.add(destination);
            realRouter.navigate(destination);
        }
    }

    /**
     * Парсить URL без навігації (для перевірки).
     *
     * @param url URL-рядок
     * @return Destination або null
     */
    public Destination parseURL(String url) {
        return realRouter.parseURL(url);
    }

    // --- Методи для тестування ---

    /**
     * Чи був викликаний handle хоча б раз.
     */
    public boolean wasHandleCalled() {
        return handleCalled;
    }

    /**
     * Чи був викликаний navigate хоча б раз.
     */
    public boolean wasNavigateCalled() {
        return navigateCalled;
    }

    /**
     * Отримати останній оброблений URL.
     */
    public String getLastHandledUrl() {
        return lastHandledUrl;
    }

    /**
     * Отримати останній маршрут навігації.
     */
    public Destination getLastNavigatedDestination() {
        return lastNavigatedDestination;
    }

    /**
     * Отримати всю історію оброблених URL.
     */
    public List<String> getHandledUrls() {
        return new ArrayList<>(handledUrls);
    }

    /**
     * Отримати всю історію навігацій.
     */
    public List<Destination> getNavigatedDestinations() {
        return new ArrayList<>(navigatedDestinations);
    }

    /**
     * Отримати кількість оброблених URL.
     */
    public int getHandleCount() {
        return handledUrls.size();
    }

    /**
     * Скинути стан (для повторного тестування).
     */
    public void reset() {
        handleCalled = false;
        navigateCalled = false;
        lastHandledUrl = null;
        lastNavigatedDestination = null;
        handledUrls.clear();
        navigatedDestinations.clear();
    }
}
