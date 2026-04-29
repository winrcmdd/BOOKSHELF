package com.bookshelf.websocket;

import com.bookshelf.db.BookEntity;

/**
 * Модель вхідної WebSocket-події (Практична 3).
 *
 * Сервер надсилає JSON-повідомлення, які парсяться у цю модель.
 * Типи подій: BOOK_ADDED, BOOK_UPDATED, BOOK_DELETED, RATING_CHANGED.
 */
public class WebSocketEvent {

    /** Тип події */
    private String type;

    /** Дані книги (для BOOK_ADDED, BOOK_UPDATED, RATING_CHANGED) */
    private BookEntity book;

    /** ID книги (для BOOK_DELETED) */
    private int bookId;

    /** Повідомлення (опціональне текстове повідомлення) */
    private String message;

    /** Timestamp події */
    private long timestamp;

    // --- Конструктори ---
    public WebSocketEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    public WebSocketEvent(String type, BookEntity book, String message) {
        this.type = type;
        this.book = book;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    // --- Геттери ---
    public String getType() { return type; }
    public BookEntity getBook() { return book; }
    public int getBookId() { return bookId; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }

    // --- Сеттери ---
    public void setType(String type) { this.type = type; }
    public void setBook(BookEntity book) { this.book = book; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public void setMessage(String message) { this.message = message; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // --- Константи типів подій ---
    public static final String TYPE_BOOK_ADDED = "BOOK_ADDED";
    public static final String TYPE_BOOK_UPDATED = "BOOK_UPDATED";
    public static final String TYPE_BOOK_DELETED = "BOOK_DELETED";
    public static final String TYPE_RATING_CHANGED = "RATING_CHANGED";
}
