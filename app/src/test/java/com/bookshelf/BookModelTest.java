package com.bookshelf;

import com.bookshelf.models.Book;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

/**
 * Тести для моделі Book — перевірка конструктора та полів.
 */
public class BookModelTest {

    @Test
    public void testBookConstructor() {
        Date now = new Date();
        Book book = new Book(1, "Назва", "Автор", 100, 4.0, true, now, "Опис");

        assertEquals(1, book.getId());
        assertEquals("Назва", book.getTitle());
        assertEquals("Автор", book.getAuthor());
        assertEquals(100, book.getPageCount());
        assertEquals(4.0, book.getRating(), 0.01);
        assertTrue(book.isRead());
        assertEquals(now, book.getPublishDate());
        assertEquals("Опис", book.getDescription());
    }

    @Test
    public void testBookWithZeroPages() {
        Book book = new Book(2, "Тест", "Автор", 0, 0.0, false, new Date(), "");
        assertEquals(0, book.getPageCount());
        assertEquals(0.0, book.getRating(), 0.01);
        assertFalse(book.isRead());
    }

    @Test
    public void testBookWithMaxRating() {
        Book book = new Book(3, "Тест", "Автор", 500, 5.0, true, new Date(), "Опис");
        assertEquals(5.0, book.getRating(), 0.01);
    }
}
