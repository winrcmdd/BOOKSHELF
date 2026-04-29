package com.bookshelf.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * DAO для таблиці books — визначає SQL-запити для CRUD операцій.
 * Room автоматично генерує реалізацію на основі анотацій.
 */
@Dao
public interface BookDao {

    /** Отримати всі книги (LiveData — UI оновлюється автоматично) */
    @Query("SELECT * FROM books ORDER BY id ASC")
    LiveData<List<BookEntity>> getAllBooks();

    /** Отримати книгу за ID (LiveData) */
    @Query("SELECT * FROM books WHERE id = :bookId")
    LiveData<BookEntity> getBookById(int bookId);

    /** Вставити одну книгу (при конфлікті — замінити) */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(BookEntity book);

    /** Вставити список книг (при конфлікті — замінити) */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BookEntity> books);

    /** Видалити книгу за ID */
    @Query("DELETE FROM books WHERE id = :bookId")
    void deleteById(int bookId);

    /** Оновити syncStatus книги */
    @Query("UPDATE books SET syncStatus = :status WHERE id = :bookId")
    void updateSyncStatus(int bookId, String status);

    /** Отримати книги зі статусом PENDING (для синхронізації) */
    @Query("SELECT * FROM books WHERE syncStatus = 'PENDING'")
    List<BookEntity> getPendingBooks();

    /** Кількість прочитаних книг */
    @Query("SELECT COUNT(*) FROM books WHERE isRead = 1")
    int getReadBooksCount();

    /** Загальна кількість книг */
    @Query("SELECT COUNT(*) FROM books")
    int getTotalBooksCount();

    /** Пошук книг за назвою або автором (Практична 3) */
    @Query("SELECT * FROM books WHERE title LIKE :query OR author LIKE :query ORDER BY title ASC")
    LiveData<List<BookEntity>> searchBooks(String query);

    /** Середній рейтинг усіх книг (Практична 3 — статистика) */
    @Query("SELECT AVG(rating) FROM books")
    double getAverageRating();

    /** Загальна кількість сторінок (Практична 3 — статистика) */
    @Query("SELECT SUM(pageCount) FROM books")
    int getTotalPages();

    /** Отримати всі книги синхронно (для тестів) */
    @Query("SELECT * FROM books ORDER BY id ASC")
    List<BookEntity> getAllBooksSync();
}
