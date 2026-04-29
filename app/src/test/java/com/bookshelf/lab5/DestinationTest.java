package com.bookshelf.lab5;

import com.bookshelf.deeplink.Destination;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Практична 5: Тести для Destination enum — маршрути навігації.
 *
 * Тести покривають:
 * - Фабричні методи
 * - Генерацію URL (toUrl)
 * - toString
 */
public class DestinationTest {

    // --- Тест 1: Фабричний метод home() ---
    @Test
    public void home_returnsHomeDestination() {
        Destination dest = Destination.home();
        assertEquals(Destination.HOME, dest);
    }

    // --- Тест 2: Фабричний метод detail() з ID ---
    @Test
    public void detail_returnsDetailWithId() {
        Destination dest = Destination.detail("42");
        assertEquals(Destination.DETAIL, dest);
        assertEquals("42", dest.getId());
    }

    // --- Тест 3: Фабричний метод catalog() з фільтром ---
    @Test
    public void catalog_returnsCatalogWithFilter() {
        Destination dest = Destination.catalog("fiction");
        assertEquals(Destination.CATALOG, dest);
        assertEquals("fiction", dest.getFilter());
    }

    // --- Тест 4: Фабричний метод catalog() без фільтра ---
    @Test
    public void catalog_nullFilter_returnsCatalogWithNullFilter() {
        Destination dest = Destination.catalog(null);
        assertEquals(Destination.CATALOG, dest);
        assertNull(dest.getFilter());
    }

    // --- Тест 5: Фабричний метод invite() з токеном ---
    @Test
    public void invite_returnsInviteWithToken() {
        Destination dest = Destination.invite("TOKEN123");
        assertEquals(Destination.INVITE, dest);
        assertEquals("TOKEN123", dest.getToken());
    }

    // --- Тест 6: toUrl для HOME ---
    @Test
    public void toUrl_home_returnsCorrectUrl() {
        assertEquals("bookshelf://home", Destination.home().toUrl());
    }

    // --- Тест 7: toUrl для DETAIL ---
    @Test
    public void toUrl_detail_returnsCorrectUrl() {
        Destination dest = Destination.detail("7");
        assertEquals("bookshelf://books/7", dest.toUrl());
    }

    // --- Тест 8: toUrl для CATALOG з фільтром ---
    @Test
    public void toUrl_catalogWithFilter_returnsCorrectUrl() {
        Destination dest = Destination.catalog("new");
        assertEquals("bookshelf://catalog?filter=new", dest.toUrl());
    }

    // --- Тест 9: toUrl для CATALOG без фільтра ---
    @Test
    public void toUrl_catalogWithoutFilter_returnsCorrectUrl() {
        Destination dest = Destination.catalog(null);
        assertEquals("bookshelf://catalog", dest.toUrl());
    }

    // --- Тест 10: toUrl для INVITE ---
    @Test
    public void toUrl_invite_returnsCorrectUrl() {
        Destination dest = Destination.invite("ABC");
        assertEquals("bookshelf://invite/ABC", dest.toUrl());
    }

    // --- Тест 11: toUrl для NOTIFICATIONS ---
    @Test
    public void toUrl_notifications_returnsCorrectUrl() {
        assertEquals("bookshelf://notifications", Destination.notifications().toUrl());
    }

    // --- Тест 12: toString для DETAIL ---
    @Test
    public void toString_detail_returnsFormattedString() {
        Destination dest = Destination.detail("99");
        assertTrue(dest.toString().contains("DETAIL"));
        assertTrue(dest.toString().contains("99"));
    }
}
