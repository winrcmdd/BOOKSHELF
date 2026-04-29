package com.bookshelf.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * DAO для роботи з таблицею authors.
 * Реалізує CRUD операції для сутності Author.
 */
@Dao
public interface AuthorDao {

    /** Зберегти автора */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AuthorEntity author);

    /** Зберегти список авторів */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AuthorEntity> authors);

    /** Видалити автора */
    @Delete
    void delete(AuthorEntity author);

    /** Прочитати список усіх авторів (LiveData) */
    @Query("SELECT * FROM authors ORDER BY id ASC")
    LiveData<List<AuthorEntity>> getAllAuthors();

    /** Прочитати список усіх авторів (синхронно) */
    @Query("SELECT * FROM authors ORDER BY id ASC")
    List<AuthorEntity> getAllAuthorsSync();

    /** Прочитати одного автора за ID */
    @Query("SELECT * FROM authors WHERE id = :authorId")
    AuthorEntity getAuthorById(int authorId);
}
