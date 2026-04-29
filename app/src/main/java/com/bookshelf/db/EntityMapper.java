package com.bookshelf.db;

import com.bookshelf.models.Author;
import com.bookshelf.models.Book;
import com.bookshelf.models.Review;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Утиліта для конвертації між Room Entity та моделями UI (Практична 2).
 *
 * Entity зберігаються в базі, а моделі (Book, Author, Review)
 * використовуються в адаптерах та UI-шарі.
 */
public class EntityMapper {

    // ==================== BOOK ====================

    /** Конвертувати BookEntity → Book (для UI) */
    public static Book toBook(BookEntity entity) {
        if (entity == null) return null;
        return new Book(
                entity.getId(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getPageCount(),
                entity.getRating(),
                entity.isRead(),
                new Date(entity.getPublishDate()),
                entity.getDescription()
        );
    }

    /** Конвертувати список BookEntity → список Book */
    public static List<Book> toBookList(List<BookEntity> entities) {
        List<Book> books = new ArrayList<>();
        if (entities != null) {
            for (BookEntity e : entities) {
                books.add(toBook(e));
            }
        }
        return books;
    }

    // ==================== AUTHOR ====================

    /** Конвертувати AuthorEntity → Author (для UI) */
    public static Author toAuthor(AuthorEntity entity) {
        if (entity == null) return null;
        return new Author(
                entity.getId(),
                entity.getName(),
                entity.getCountry(),
                entity.getBirthYear(),
                entity.getBooksCount(),
                entity.getBiography(),
                entity.isAlive()
        );
    }

    /** Конвертувати список AuthorEntity → список Author */
    public static List<Author> toAuthorList(List<AuthorEntity> entities) {
        List<Author> authors = new ArrayList<>();
        if (entities != null) {
            for (AuthorEntity e : entities) {
                authors.add(toAuthor(e));
            }
        }
        return authors;
    }

    // ==================== REVIEW ====================

    /** Конвертувати ReviewEntity → Review (для UI) */
    public static Review toReview(ReviewEntity entity) {
        if (entity == null) return null;
        return new Review(
                entity.getId(),
                entity.getBookId(),
                entity.getReviewerName(),
                entity.getText(),
                entity.getScore(),
                new Date(entity.getCreatedAt()),
                entity.isRecommended()
        );
    }

    /** Конвертувати список ReviewEntity → список Review */
    public static List<Review> toReviewList(List<ReviewEntity> entities) {
        List<Review> reviews = new ArrayList<>();
        if (entities != null) {
            for (ReviewEntity e : entities) {
                reviews.add(toReview(e));
            }
        }
        return reviews;
    }
}
