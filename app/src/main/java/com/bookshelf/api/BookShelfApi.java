package com.bookshelf.api;

import com.bookshelf.db.AuthorEntity;
import com.bookshelf.db.BookEntity;
import com.bookshelf.db.ReviewEntity;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * REST API контракт для застосунку BookShelf (Практична 2).
 *
 * Базовий URL: https://api.bookshelf.example.com/v1/
 *
 * ┌──────────┬──────────────────────────┬──────────────────────────────────┬──────────────────────────────────────────┐
 * │  Метод   │  Шлях                    │  Що повертає                     │  Тіло / параметри                        │
 * ├──────────┼──────────────────────────┼──────────────────────────────────┼──────────────────────────────────────────┤
 * │  GET     │  /books                  │  List<BookEntity> — усі книги    │  —                                       │
 * │  GET     │  /books/{id}             │  BookEntity — одна книга         │  @Path id: int                           │
 * │  POST    │  /books                  │  BookEntity — створена книга     │  @Body BookEntity (title, author, ...)   │
 * │  PUT     │  /books/{id}             │  BookEntity — оновлена книга     │  @Path id + @Body BookEntity             │
 * │  DELETE  │  /books/{id}             │  Void                            │  @Path id: int                           │
 * │  GET     │  /authors                │  List<AuthorEntity> — усі автори │  —                                       │
 * │  GET     │  /books/{id}/reviews     │  List<ReviewEntity> — відгуки    │  @Path id: int (bookId)                  │
 * │  POST    │  /books/{id}/reviews     │  ReviewEntity — створений відгук │  @Path id + @Body ReviewEntity           │
 * └──────────┴──────────────────────────┴──────────────────────────────────┴──────────────────────────────────────────┘
 */
public interface BookShelfApi {

    // ==================== BOOKS ====================

    /** GET /books — отримати список усіх книг */
    @GET("books")
    Call<List<BookEntity>> getBooks();

    /** GET /books/{id} — отримати одну книгу за ID */
    @GET("books/{id}")
    Call<BookEntity> getBookById(@Path("id") int id);

    /** POST /books — створити нову книгу */
    @POST("books")
    Call<BookEntity> createBook(@Body BookEntity book);

    /** PUT /books/{id} — оновити існуючу книгу */
    @PUT("books/{id}")
    Call<BookEntity> updateBook(@Path("id") int id, @Body BookEntity book);

    /** DELETE /books/{id} — видалити книгу */
    @DELETE("books/{id}")
    Call<Void> deleteBook(@Path("id") int id);

    // ==================== AUTHORS ====================

    /** GET /authors — отримати список усіх авторів */
    @GET("authors")
    Call<List<AuthorEntity>> getAuthors();

    // ==================== REVIEWS ====================

    /** GET /books/{id}/reviews — отримати відгуки для книги */
    @GET("books/{bookId}/reviews")
    Call<List<ReviewEntity>> getReviewsForBook(@Path("bookId") int bookId);

    /** POST /books/{id}/reviews — додати відгук до книги */
    @POST("books/{bookId}/reviews")
    Call<ReviewEntity> createReview(@Path("bookId") int bookId, @Body ReviewEntity review);
}
