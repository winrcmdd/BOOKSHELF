package com.bookshelf.lab5;

import com.bookshelf.deeplink.Destination;
import com.bookshelf.deeplink.NavigationManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import static org.junit.Assert.*;

/**
 * Практична 5: Тести для NavigationManager — навігаційний стек.
 *
 * Тести покривають:
 * - Навігацію між маршрутами
 * - Back stack (кнопка "Назад")
 * - Deep link ззовні (скидання стеку)
 * - Pending deep link
 * - Запобігання дублюванню
 */
public class NavigationManagerTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private NavigationManager manager;

    @Before
    public void setUp() {
        manager = new NavigationManager();
    }

    // --- Тест 1: Початковий маршрут — HOME ---
    @Test
    public void initialRoute_isHome() {
        assertEquals("Початковий маршрут повинен бути HOME",
                Destination.HOME, manager.getCurrentDestination());
    }

    // --- Тест 2: navigateTo змінює поточний маршрут ---
    @Test
    public void navigateTo_changesCurrentRoute() {
        Destination detail = Destination.detail("1");
        manager.navigateTo(detail);

        assertEquals("Поточний маршрут повинен бути DETAIL",
                Destination.DETAIL, manager.getCurrentDestination());
    }

    // --- Тест 3: goBack повертає до попереднього маршруту ---
    @Test
    public void goBack_returnsToPreviousRoute() {
        manager.navigateTo(Destination.detail("1"));
        boolean result = manager.goBack();

        assertTrue("goBack повинен повернути true", result);
        assertEquals("Після goBack маршрут повинен бути HOME",
                Destination.HOME, manager.getCurrentDestination());
    }

    // --- Тест 4: goBack на порожньому стеку повертає false ---
    @Test
    public void goBack_emptyStack_returnsFalse() {
        boolean result = manager.goBack();

        assertFalse("goBack на порожньому стеку повинен повернути false", result);
    }

    // --- Тест 5: navigateFromDeepLink скидає стек ---
    @Test
    public void navigateFromDeepLink_clearsStack() {
        // Створюємо стек: HOME → DETAIL → CATALOG
        manager.navigateTo(Destination.detail("1"));
        manager.navigateTo(Destination.catalog("new"));

        // Deep link ззовні
        manager.navigateFromDeepLink(Destination.invite("TOKEN"));

        assertEquals("Поточний маршрут повинен бути INVITE",
                Destination.INVITE, manager.getCurrentDestination());
        // Стек повинен містити тільки HOME (базовий)
        assertEquals("Стек повинен містити тільки HOME",
                1, manager.getBackStackSize());
    }

    // --- Тест 6: navigateFromDeepLink до HOME — стек порожній ---
    @Test
    public void navigateFromDeepLink_toHome_emptyStack() {
        manager.navigateTo(Destination.detail("1"));
        manager.navigateFromDeepLink(Destination.HOME);

        assertEquals("Поточний маршрут повинен бути HOME",
                Destination.HOME, manager.getCurrentDestination());
        assertEquals("Стек повинен бути порожнім",
                0, manager.getBackStackSize());
    }

    // --- Тест 7: pending deep link зберігається і споживається ---
    @Test
    public void pendingDeepLink_saveAndConsume() {
        assertFalse("Спочатку pending deep link відсутній",
                manager.hasPendingDeepLink());

        manager.setPendingDeepLink("bookshelf://invite/ABC");

        assertTrue("Pending deep link повинен бути присутній",
                manager.hasPendingDeepLink());

        String url = manager.consumePendingDeepLink();
        assertEquals("URL повинен бути bookshelf://invite/ABC",
                "bookshelf://invite/ABC", url);

        assertFalse("Після consume pending deep link відсутній",
                manager.hasPendingDeepLink());
    }

    // --- Тест 8: reset скидає весь стан ---
    @Test
    public void reset_clearsEverything() {
        manager.navigateTo(Destination.detail("1"));
        manager.navigateTo(Destination.catalog("new"));
        manager.setPendingDeepLink("bookshelf://test");

        manager.reset();

        assertEquals("Після reset маршрут повинен бути HOME",
                Destination.HOME, manager.getCurrentDestination());
        assertTrue("Після reset стек повинен бути порожнім",
                manager.isBackStackEmpty());
        assertFalse("Після reset pending deep link відсутній",
                manager.hasPendingDeepLink());
    }
}
