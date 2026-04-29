package com.bookshelf.deeplink;

import android.util.Log;

import java.net.URI;
import java.net.URLDecoder;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Практична 5: Deep Links — маршрутизатор глибоких посилань.
 *
 * Клас DeepLinkRouter відповідає за:
 * 1. Розбір (парсинг) вхідних URL → типізований маршрут Destination
 * 2. Обробку посилань (handle) — парсинг + навігація
 * 3. Виконання навігації (navigate) за маршрутом
 *
 * Підтримувані URI-схеми:
 * - Кастомна: bookshelf://...
 * - HTTPS (Universal/App Links): https://bookshelf.com/...
 *
 * Таблиця маршрутів:
 * | URL                                    | Destination          |
 * |----------------------------------------|----------------------|
 * | bookshelf://home                       | HOME                 |
 * | bookshelf://books/{id}                 | DETAIL(id)           |
 * | bookshelf://catalog                    | CATALOG(null)        |
 * | bookshelf://catalog?filter=new         | CATALOG("new")       |
 * | bookshelf://invite/{token}             | INVITE(token)        |
 * | bookshelf://notifications              | NOTIFICATIONS        |
 * | https://bookshelf.com/books/{id}       | DETAIL(id)           |
 * | https://bookshelf.com/catalog?filter=x | CATALOG("x")         |
 * | https://bookshelf.com/invite/{token}   | INVITE(token)        |
 * | https://bookshelf.com/notifications    | NOTIFICATIONS        |
 *
 * Використовує java.net.URI для парсингу (сумісність з unit-тестами).
 */
public class DeepLinkRouter {

    private static final String TAG = "DeepLinkRouter";

    /** Кастомна URI-схема застосунку */
    public static final String CUSTOM_SCHEME = "bookshelf";

    /** Хост для HTTPS-посилань (App Links) */
    public static final String HTTPS_HOST = "bookshelf.com";

    /** Менеджер навігації для управління стеком */
    private final NavigationManager navigationManager;

    /**
     * Створює DeepLinkRouter з прив'язкою до NavigationManager.
     *
     * @param navigationManager менеджер навігаційного стеку
     */
    public DeepLinkRouter(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    /**
     * Розбирає URL-рядок і повертає типізований маршрут.
     * Використовує java.net.URI для парсингу (працює в unit-тестах без Android).
     *
     * @param url вхідний URL-рядок
     * @return Destination або null, якщо URL не розпізнаний
     */
    public Destination parseURL(String url) {
        if (url == null || url.isEmpty()) {
            Log.w(TAG, "parseURL: порожній або null URL");
            return null;
        }

        try {
            // Для кастомної схеми bookshelf:// java.net.URI вважає host = authority
            // bookshelf://books/123 → scheme=bookshelf, schemeSpecificPart=//books/123
            // Тому парсимо вручну для кастомної схеми

            String scheme;
            String pathAndQuery;

            if (url.startsWith(CUSTOM_SCHEME + "://")) {
                scheme = CUSTOM_SCHEME;
                pathAndQuery = url.substring((CUSTOM_SCHEME + "://").length());
            } else if (url.startsWith("https://")) {
                scheme = "https";
                // Видаляємо https://bookshelf.com
                String afterScheme = url.substring("https://".length());
                int slashIdx = afterScheme.indexOf('/');
                if (slashIdx < 0) {
                    // https://bookshelf.com без шляху
                    String host = afterScheme.contains("?") ? afterScheme.substring(0, afterScheme.indexOf('?')) : afterScheme;
                    if (!HTTPS_HOST.equals(host)) return null;
                    return Destination.home();
                }
                String host = afterScheme.substring(0, slashIdx);
                if (!HTTPS_HOST.equals(host)) {
                    Log.w(TAG, "parseURL: невідомий хост: " + host);
                    return null;
                }
                pathAndQuery = afterScheme.substring(slashIdx + 1);
            } else {
                Log.w(TAG, "parseURL: невідома схема: " + url);
                return null;
            }

            // Розбираємо pathAndQuery: "books/123" або "catalog?filter=new"
            String path;
            Map<String, String> queryParams = new LinkedHashMap<>();

            int queryIdx = pathAndQuery.indexOf('?');
            if (queryIdx >= 0) {
                path = pathAndQuery.substring(0, queryIdx);
                String queryString = pathAndQuery.substring(queryIdx + 1);
                queryParams = parseQueryString(queryString);
            } else {
                path = pathAndQuery;
            }

            // Розбираємо шлях на сегменти
            String[] segments = path.isEmpty() ? new String[0] : path.split("/");

            return resolveDestination(segments, queryParams);

        } catch (Exception e) {
            Log.e(TAG, "parseURL: помилка парсингу URL: " + url, e);
            return null;
        }
    }

    /**
     * Точка входу: парсить URL і виконує навігацію.
     * Некоректні або невідомі посилання ігноруються (не кидають crash).
     *
     * @param url вхідний URL-рядок
     */
    public void handle(String url) {
        Log.d(TAG, "handle: обробка URL: " + url);
        Destination destination = parseURL(url);
        if (destination != null) {
            navigate(destination);
        } else {
            Log.w(TAG, "handle: URL не розпізнаний, навігація не виконана: " + url);
        }
    }

    /**
     * Виконує навігацію за типізованим маршрутом.
     * Оновлює поточний маршрут у NavigationManager.
     *
     * @param destination цільовий маршрут
     */
    public void navigate(Destination destination) {
        Log.d(TAG, "navigate: перехід до " + destination);
        navigationManager.navigateTo(destination);
    }

    /**
     * Повертає NavigationManager для доступу до стану навігації.
     */
    public NavigationManager getNavigationManager() {
        return navigationManager;
    }

    // --- Приватні методи ---

    /**
     * Розпізнає маршрут за сегментами шляху та query-параметрами.
     */
    private Destination resolveDestination(String[] segments, Map<String, String> queryParams) {
        if (segments.length == 0) {
            return Destination.home();
        }

        String firstSegment = segments[0];

        switch (firstSegment) {
            case "home":
                return Destination.home();

            case "books":
                // books/123 → DETAIL("123")
                if (segments.length >= 2 && !segments[1].isEmpty()) {
                    return Destination.detail(segments[1]);
                }
                return Destination.home();

            case "catalog":
                // catalog?filter=new → CATALOG("new")
                // catalog → CATALOG(null)
                String filter = queryParams.get("filter");
                return Destination.catalog(filter);

            case "invite":
                // invite/TOKEN → INVITE("TOKEN")
                if (segments.length >= 2 && !segments[1].isEmpty()) {
                    return Destination.invite(segments[1]);
                }
                return null;

            case "notifications":
                return Destination.notifications();

            default:
                Log.w(TAG, "resolveDestination: невідомий маршрут: " + firstSegment);
                return null;
        }
    }

    /**
     * Парсить query-рядок у Map.
     * Наприклад: "filter=new&page=1" → {"filter": "new", "page": "1"}
     */
    private Map<String, String> parseQueryString(String queryString) {
        Map<String, String> params = new LinkedHashMap<>();
        if (queryString == null || queryString.isEmpty()) return params;

        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            int eqIdx = pair.indexOf('=');
            if (eqIdx > 0) {
                String key = pair.substring(0, eqIdx);
                String value = eqIdx < pair.length() - 1 ? pair.substring(eqIdx + 1) : "";
                try {
                    params.put(URLDecoder.decode(key, "UTF-8"),
                            URLDecoder.decode(value, "UTF-8"));
                } catch (Exception e) {
                    params.put(key, value);
                }
            }
        }
        return params;
    }
}
