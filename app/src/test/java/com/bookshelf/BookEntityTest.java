package com.bookshelf;

import com.bookshelf.db.BookEntity;
import com.bookshelf.models.SyncStatus;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Тести для BookEntity — перевірка створення, геттерів/сеттерів, syncStatus.
 */
public class BookEntityTest {

    private BookEntity book;

    @Before
    public void setUp() {
        book = new BookEntity();
        book.setId(1);
        book.setTitle("Кобзар");
        book.setAuthor("Тарас Шевченко");
        book.setPageCount(300);
        book.setRating(4.8);
        book.setRead(true);
        book.setPublishDate(1000000L);
        book.setDescription("Збірка поезій");
    }

    @Test
    public void testBookCreation() {
        assertNotNull("BookEntity не повинен бути null", book);
        assertEquals(1, book.getId());
        assertEquals("Кобзар", book.getTitle());
    }

    @Test
    public void testBookGettersSetters() {
        assertEquals("Тарас Шевченко", book.getAuthor());
        assertEquals(300, book.getPageCount());
        assertEquals(4.8, book.getRating(), 0.01);
        assertTrue(book.isRead());
        assertEquals(1000000L, book.getPublishDate());
        assertEquals("Збірка поезій", book.getDescription());
    }

    @Test
    public void testDefaultSyncStatusIsSynced() {
        BookEntity newBook = new BookEntity();
        assertEquals("За замовчуванням syncStatus має бути SYNCED",
                SyncStatus.SYNCED.name(), newBook.getSyncStatus());
    }

    @Test
    public void testSyncStatusPending() {
        book.setSyncStatus(SyncStatus.PENDING.name());
        assertEquals(SyncStatus.PENDING.name(), book.getSyncStatus());
    }

    @Test
    public void testSyncStatusError() {
        book.setSyncStatus(SyncStatus.ERROR.name());
        assertEquals(SyncStatus.ERROR.name(), book.getSyncStatus());
    }

    @Test
    public void testSetReadFalse() {
        book.setRead(false);
        assertFalse(book.isRead());
    }
}
