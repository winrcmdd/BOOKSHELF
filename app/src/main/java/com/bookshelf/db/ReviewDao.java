package com.bookshelf.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * DAO для роботи з таблицею reviews.
 * Реалізує CRUD операції для сутності Review.
 */
@Dao
public interface ReviewDao {

    /** Зберегти відгук */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ReviewEntity review);

    /** Зберегти список відгуків */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ReviewEntity> reviews);

    /** Видалити відгук */
    @Delete
    void delete(ReviewEntity review);

    /** Прочитати всі відгуки для книги (LiveData) */
    @Query("SELECT * FROM reviews WHERE bookId = :bookId ORDER BY createdAt DESC")
    LiveData<List<ReviewEntity>> getReviewsForBook(int bookId);

    /** Прочитати всі відгуки для книги (синхронно) */
    @Query("SELECT * FROM reviews WHERE bookId = :bookId ORDER BY createdAt DESC")
    List<ReviewEntity> getReviewsForBookSync(int bookId);

    /** Прочитати один відгук за ID */
    @Query("SELECT * FROM reviews WHERE id = :reviewId")
    ReviewEntity getReviewById(int reviewId);
}
