package com.bookshelf.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.bookshelf.db.BookEntity;
import com.bookshelf.repository.BookRepository;
import com.bookshelf.websocket.ConnectionState;
import com.bookshelf.websocket.SocketManager;
import com.bookshelf.websocket.WebSocketEvent;

import java.util.List;

/**
 * ViewModel для книг (Практична 2 + 3).
 * Зберігає дані при повороті екрану.
 * Надає LiveData для UI: список книг, стан WS-з'єднання, останню подію.
 */
public class BookViewModel extends AndroidViewModel {

    private final BookRepository repository;
    private final LiveData<List<BookEntity>> allBooks;

    // Пошук (Практична 3)
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    public BookViewModel(@NonNull Application application) {
        super(application);
        repository = new BookRepository(application);
        allBooks = repository.getAllBooks();
    }

    // ==================== CRUD ====================

    public LiveData<List<BookEntity>> getAllBooks() {
        return allBooks;
    }

    public LiveData<BookEntity> getBookById(int bookId) {
        return repository.getBookById(bookId);
    }

    public void insertBook(BookEntity book) {
        repository.insertBook(book);
    }

    public void deleteBook(int bookId) {
        repository.deleteBook(bookId);
    }

    public void getReadBooksCount(BookRepository.CountCallback callback) {
        repository.getReadBooksCount(callback);
    }

    public void getTotalBooksCount(BookRepository.CountCallback callback) {
        repository.getTotalBooksCount(callback);
    }

    // ==================== ПОШУК (Практична 3) ====================

    public LiveData<List<BookEntity>> searchBooks(String query) {
        return repository.searchBooks(query);
    }

    // ==================== WEBSOCKET (Практична 3) ====================

    /** Стан WebSocket-з'єднання */
    public LiveData<ConnectionState> getConnectionState() {
        return SocketManager.getInstance().getConnectionState();
    }

    /** Остання WS-подія */
    public LiveData<WebSocketEvent> getLastEvent() {
        return SocketManager.getInstance().getLastEvent();
    }

    /** Підключитись до WebSocket */
    public void connectWebSocket() {
        SocketManager.getInstance().connect("ws://bookshelf-server.example.com/ws");
    }

    /** Відключитись від WebSocket */
    public void disconnectWebSocket() {
        SocketManager.getInstance().disconnect();
    }
}
