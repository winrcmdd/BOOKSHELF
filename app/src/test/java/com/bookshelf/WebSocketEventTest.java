package com.bookshelf;

import com.bookshelf.db.BookEntity;
import com.bookshelf.websocket.WebSocketEvent;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Тести для WebSocketEvent — перевірка моделі WS-подій.
 */
public class WebSocketEventTest {

    private WebSocketEvent event;

    @Before
    public void setUp() {
        event = new WebSocketEvent();
    }

    @Test
    public void testEventTypeConstants() {
        assertEquals("BOOK_ADDED", WebSocketEvent.TYPE_BOOK_ADDED);
        assertEquals("BOOK_UPDATED", WebSocketEvent.TYPE_BOOK_UPDATED);
        assertEquals("BOOK_DELETED", WebSocketEvent.TYPE_BOOK_DELETED);
        assertEquals("RATING_CHANGED", WebSocketEvent.TYPE_RATING_CHANGED);
    }

    @Test
    public void testSetAndGetType() {
        event.setType(WebSocketEvent.TYPE_BOOK_ADDED);
        assertEquals(WebSocketEvent.TYPE_BOOK_ADDED, event.getType());
    }

    @Test
    public void testSetAndGetMessage() {
        event.setMessage("Нова книга додана");
        assertEquals("Нова книга додана", event.getMessage());
    }

    @Test
    public void testSetAndGetTimestamp() {
        long now = System.currentTimeMillis();
        event.setTimestamp(now);
        assertEquals(now, event.getTimestamp());
    }

    @Test
    public void testSetAndGetBook() {
        BookEntity book = new BookEntity();
        book.setTitle("Тест");
        book.setAuthor("Автор");
        event.setBook(book);
        assertNotNull(event.getBook());
        assertEquals("Тест", event.getBook().getTitle());
    }

    @Test
    public void testSetAndGetBookId() {
        event.setBookId(42);
        assertEquals(42, event.getBookId());
    }

    @Test
    public void testEventWithNullBook() {
        event.setType(WebSocketEvent.TYPE_BOOK_DELETED);
        event.setBookId(5);
        event.setBook(null);
        assertNull(event.getBook());
        assertEquals(5, event.getBookId());
    }
}
