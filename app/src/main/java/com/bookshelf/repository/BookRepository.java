package com.bookshelf.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.bookshelf.api.MockApiService;
import com.bookshelf.db.AppDatabase;
import com.bookshelf.db.BookDao;
import com.bookshelf.db.BookEntity;
import com.bookshelf.models.SyncStatus;
import com.bookshelf.websocket.SocketManager;
import com.bookshelf.websocket.WebSocketEvent;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository для книг — єдина точка доступу до даних (Практична 2 + 3).
 *
 * Offline-first стратегія:
 * 1. Читання — завжди з Room (LiveData → UI)
 * 2. Запис — спочатку в Room (PENDING), потім синхронізація з API
 * 3. WebSocket — real-time оновлення від сервера записуються в Room,
 *    LiveData автоматично оновлює UI
 */
public class BookRepository {

    private final BookDao bookDao;
    private final MockApiService apiService;
    private final ExecutorService executor;

    public BookRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        bookDao = db.bookDao();
        apiService = new MockApiService();
        executor = Executors.newFixedThreadPool(2);

        // Практична 3: підписуємось на WebSocket-події
        setupWebSocketListener();
    }

    // ==================== CRUD ОПЕРАЦІЇ ====================

    public LiveData<List<BookEntity>> getAllBooks() {
        return bookDao.getAllBooks();
    }

    public LiveData<BookEntity> getBookById(int bookId) {
        return bookDao.getBookById(bookId);
    }

    public void insertBook(BookEntity book) {
        book.setSyncStatus(SyncStatus.PENDING.name());
        executor.execute(() -> {
            bookDao.insert(book);
            syncBookToServer(book);
        });
    }

    public void deleteBook(int bookId) {
        executor.execute(() -> {
            bookDao.deleteById(bookId);
            apiService.deleteBook(bookId, new MockApiService.ApiCallback<Void>() {
                @Override
                public void onSuccess(Void result) {}
                @Override
                public void onError(String errorMessage) {}
            });
        });
    }

    public void getReadBooksCount(CountCallback callback) {
        executor.execute(() -> {
            int count = bookDao.getReadBooksCount();
            callback.onResult(count);
        });
    }

    public void getTotalBooksCount(CountCallback callback) {
        executor.execute(() -> {
            int count = bookDao.getTotalBooksCount();
            callback.onResult(count);
        });
    }

    // ==================== ПОШУК (Практична 3) ====================

    /**
     * Пошук книг за назвою або автором.
     */
    public LiveData<List<BookEntity>> searchBooks(String query) {
        return bookDao.searchBooks("%" + query + "%");
    }

    // ==================== СИНХРОНІЗАЦІЯ З СЕРВЕРОМ ====================

    public void refreshFromServer() {
        apiService.fetchBooks(new MockApiService.ApiCallback<List<BookEntity>>() {
            @Override
            public void onSuccess(List<BookEntity> serverBooks) {
                executor.execute(() -> {
                    for (BookEntity book : serverBooks) {
                        book.setSyncStatus(SyncStatus.SYNCED.name());
                    }
                    bookDao.insertAll(serverBooks);
                });
            }
            @Override
            public void onError(String errorMessage) {}
        });
    }

    public void syncPendingBooks() {
        executor.execute(() -> {
            List<BookEntity> pending = bookDao.getPendingBooks();
            for (BookEntity book : pending) {
                syncBookToServer(book);
            }
        });
    }

    private void syncBookToServer(BookEntity book) {
        apiService.createBook(book, new MockApiService.ApiCallback<BookEntity>() {
            @Override
            public void onSuccess(BookEntity result) {
                executor.execute(() ->
                    bookDao.updateSyncStatus(book.getId(), SyncStatus.SYNCED.name())
                );
            }
            @Override
            public void onError(String errorMessage) {
                executor.execute(() ->
                    bookDao.updateSyncStatus(book.getId(), SyncStatus.ERROR.name())
                );
            }
        });
    }

    // ==================== WEBSOCKET ІНТЕГРАЦІЯ (Практична 3) ====================

    /**
     * Підписуємось на WebSocket-події.
     * При отриманні BOOK_ADDED — зберігаємо нову книгу в Room.
     * LiveData автоматично оновить UI.
     */
    private void setupWebSocketListener() {
        SocketManager.getInstance().onMessage(event -> {
            if (event == null || event.getType() == null) return;

            switch (event.getType()) {
                case WebSocketEvent.TYPE_BOOK_ADDED:
                    if (event.getBook() != null) {
                        executor.execute(() -> {
                            BookEntity book = event.getBook();
                            book.setSyncStatus(SyncStatus.SYNCED.name());
                            bookDao.insert(book);
                        });
                    }
                    break;

                case WebSocketEvent.TYPE_BOOK_UPDATED:
                case WebSocketEvent.TYPE_RATING_CHANGED:
                    if (event.getBook() != null) {
                        executor.execute(() -> {
                            BookEntity book = event.getBook();
                            book.setSyncStatus(SyncStatus.SYNCED.name());
                            bookDao.insert(book);
                        });
                    }
                    break;

                case WebSocketEvent.TYPE_BOOK_DELETED:
                    if (event.getBookId() > 0) {
                        executor.execute(() -> bookDao.deleteById(event.getBookId()));
                    }
                    break;
            }
        });
    }

    // ==================== CALLBACK ====================
    public interface CountCallback {
        void onResult(int count);
    }
}
