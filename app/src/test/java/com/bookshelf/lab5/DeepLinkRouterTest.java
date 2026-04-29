package com.bookshelf.lab5;

import com.bookshelf.deeplink.DeepLinkRouter;
import com.bookshelf.deeplink.Destination;
import com.bookshelf.deeplink.NavigationManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import static org.junit.Assert.*;

/**
 * Практична 5: Тести для DeepLinkRouter — парсинг URL та навігація.
 *
 * Тести покривають:
 * 1. Парсинг кастомної URI-схеми bookshelf://
 * 2. Парсинг HTTPS-схеми https://bookshelf.com/
 * 3. Обробку невідомих та порожніх URL
 * 4. Метод handle() — делегування навігації
 * 5. Метод navigate() — оновлення поточного маршруту
 * 6. Генерацію URL (кнопка "Поділитись")
 */
public class DeepLinkRouterTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private DeepLinkRouter router;
    private NavigationManager navigationManager;

    @Before
    public void setUp() {
        navigationManager = new NavigationManager();
        router = new DeepLinkRouter(navigationManager);
    }

    // --- Тест 1: parseURL("bookshelf://books/123") → DETAIL("123") ---
    @Test
    public void parseURL_booksDetail_returnsDetailWithId() {
        Destination result = router.parseURL("bookshelf://books/123");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути DETAIL", Destination.DETAIL, result);
        assertEquals("ID книги повинен бути 123", "123", result.getId());
    }

    // --- Тест 2: parseURL("bookshelf://catalog?filter=new") → CATALOG("new") ---
    @Test
    public void parseURL_catalogWithFilter_returnsCatalogWithFilter() {
        Destination result = router.parseURL("bookshelf://catalog?filter=new");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути CATALOG", Destination.CATALOG, result);
        assertEquals("Фільтр повинен бути 'new'", "new", result.getFilter());
    }

    // --- Тест 3: parseURL("bookshelf://catalog") → CATALOG(null) ---
    @Test
    public void parseURL_catalogWithoutFilter_returnsCatalogWithNullFilter() {
        Destination result = router.parseURL("bookshelf://catalog");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути CATALOG", Destination.CATALOG, result);
        assertNull("Фільтр повинен бути null", result.getFilter());
    }

    // --- Тест 4: parseURL("bookshelf://invite/ABC") → INVITE("ABC") ---
    @Test
    public void parseURL_inviteWithToken_returnsInviteWithToken() {
        Destination result = router.parseURL("bookshelf://invite/ABC");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути INVITE", Destination.INVITE, result);
        assertEquals("Токен повинен бути 'ABC'", "ABC", result.getToken());
    }

    // --- Тест 5: parseURL("https://bookshelf.com/books/999") → DETAIL("999") ---
    @Test
    public void parseURL_httpsBooks_returnsDetailWithId() {
        Destination result = router.parseURL("https://bookshelf.com/books/999");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути DETAIL", Destination.DETAIL, result);
        assertEquals("ID книги повинен бути 999", "999", result.getId());
    }

    // --- Тест 6: parseURL("bookshelf://unknown/route") → null ---
    @Test
    public void parseURL_unknownRoute_returnsNull() {
        Destination result = router.parseURL("bookshelf://unknown/route");

        assertNull("Невідомий маршрут повинен повертати null", result);
    }

    // --- Тест 7: parseURL("") → null ---
    @Test
    public void parseURL_emptyString_returnsNull() {
        Destination result = router.parseURL("");

        assertNull("Порожній рядок повинен повертати null", result);
    }

    // --- Тест 8: handle("bookshelf://books/123") викликає navigate(DETAIL("123")) ---
    @Test
    public void handle_validUrl_navigatesToCorrectDestination() {
        router.handle("bookshelf://books/123");

        Destination current = navigationManager.getCurrentDestination();
        assertNotNull("Поточний маршрут не повинен бути null", current);
        assertEquals("Поточний маршрут повинен бути DETAIL", Destination.DETAIL, current);
        assertEquals("ID книги повинен бути 123", "123", current.getId());
    }

    // --- Тест 9: handle("bookshelf://invalid") не викликає navigate ---
    @Test
    public void handle_invalidUrl_doesNotNavigate() {
        // Початковий маршрут — HOME
        Destination before = navigationManager.getCurrentDestination();
        assertEquals("Початковий маршрут повинен бути HOME", Destination.HOME, before);

        router.handle("bookshelf://invalid");

        Destination after = navigationManager.getCurrentDestination();
        assertEquals("Маршрут не повинен змінитися", Destination.HOME, after);
    }

    // --- Тест 10: після navigate(DETAIL("123")) поточний маршрут = DETAIL("123") ---
    @Test
    public void navigate_detail_updatesCurrentRoute() {
        Destination detail = Destination.detail("123");
        router.navigate(detail);

        Destination current = navigationManager.getCurrentDestination();
        assertNotNull("Поточний маршрут не повинен бути null", current);
        assertEquals("Поточний маршрут повинен бути DETAIL", Destination.DETAIL, current);
        assertEquals("ID книги повинен бути 123", "123", current.getId());
    }

    // --- Тест 11: кнопка "Поділитись" генерує коректний URL ---
    @Test
    public void destination_toUrl_generatesCorrectUrl() {
        Destination detail = Destination.detail("42");
        String url = detail.toUrl();

        assertNotNull("URL не повинен бути null", url);
        assertEquals("URL повинен бути bookshelf://books/42",
                "bookshelf://books/42", url);
    }

    // --- Тест 12: MockDeepLinkRouter при введенні URL викликає handle ---
    @Test
    public void mockRouter_handleManualInput_callsHandle() {
        com.bookshelf.deeplink.MockDeepLinkRouter mockRouter =
                new com.bookshelf.deeplink.MockDeepLinkRouter(router);

        assertFalse("handle не повинен бути викликаний до введення URL",
                mockRouter.wasHandleCalled());

        mockRouter.handleManualInput("bookshelf://books/123");

        assertTrue("handle повинен бути викликаний після введення URL",
                mockRouter.wasHandleCalled());
        assertTrue("navigate повинен бути викликаний для валідного URL",
                mockRouter.wasNavigateCalled());
        assertEquals("Останній URL повинен бути bookshelf://books/123",
                "bookshelf://books/123", mockRouter.getLastHandledUrl());
    }

    // --- Тест 13: parseURL("bookshelf://home") → HOME ---
    @Test
    public void parseURL_home_returnsHome() {
        Destination result = router.parseURL("bookshelf://home");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути HOME", Destination.HOME, result);
    }

    // --- Тест 14: parseURL("bookshelf://notifications") → NOTIFICATIONS ---
    @Test
    public void parseURL_notifications_returnsNotifications() {
        Destination result = router.parseURL("bookshelf://notifications");

        assertNotNull("Маршрут не повинен бути null", result);
        assertEquals("Маршрут повинен бути NOTIFICATIONS",
                Destination.NOTIFICATIONS, result);
    }

    // --- Тест 15: parseURL(null) → null ---
    @Test
    public void parseURL_null_returnsNull() {
        Destination result = router.parseURL(null);

        assertNull("null URL повинен повертати null", result);
    }
}
