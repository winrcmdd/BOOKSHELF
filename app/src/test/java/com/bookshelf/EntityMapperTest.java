package com.bookshelf;

import com.bookshelf.db.AuthorEntity;
import com.bookshelf.db.BookEntity;
import com.bookshelf.db.EntityMapper;
import com.bookshelf.db.ReviewEntity;
import com.bookshelf.models.Author;
import com.bookshelf.models.Book;
import com.bookshelf.models.Review;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Тести для EntityMapper — перевірка конвертації Entity <-> Model.
 */
public class EntityMapperTest {

    @Test
    public void testBookEntityToBook() {
        BookEntity entity = new BookEntity();
        entity.setId(1);
        entity.setTitle("Тестова книга");
        entity.setAuthor("Автор");
        entity.setPageCount(200);
        entity.setRating(4.5);
        entity.setRead(true);
        entity.setPublishDate(1000000L);
        entity.setDescription("Опис");

        Book book = EntityMapper.toBook(entity);

        assertNotNull(book);
        assertEquals(1, book.getId());
        assertEquals("Тестова книга", book.getTitle());
        assertEquals("Автор", book.getAuthor());
        assertEquals(200, book.getPageCount());
        assertEquals(4.5, book.getRating(), 0.01);
        assertTrue(book.isRead());
    }

    @Test
    public void testNullBookEntityReturnsNull() {
        assertNull(EntityMapper.toBook(null));
    }

    @Test
    public void testBookEntityListToBookList() {
        List<BookEntity> entities = new ArrayList<>();
        BookEntity b1 = new BookEntity();
        b1.setTitle("Книга 1");
        BookEntity b2 = new BookEntity();
        b2.setTitle("Книга 2");
        entities.add(b1);
        entities.add(b2);

        List<Book> books = EntityMapper.toBookList(entities);
        assertEquals(2, books.size());
        assertEquals("Книга 1", books.get(0).getTitle());
        assertEquals("Книга 2", books.get(1).getTitle());
    }

    @Test
    public void testEmptyListReturnsEmptyList() {
        List<Book> books = EntityMapper.toBookList(new ArrayList<>());
        assertNotNull(books);
        assertTrue(books.isEmpty());
    }

    @Test
    public void testNullListReturnsEmptyList() {
        List<Book> books = EntityMapper.toBookList(null);
        assertNotNull(books);
        assertTrue(books.isEmpty());
    }

    @Test
    public void testAuthorEntityToAuthor() {
        AuthorEntity entity = new AuthorEntity();
        entity.setId(1);
        entity.setName("Тарас Шевченко");
        entity.setCountry("Україна");
        entity.setBirthYear(1814);
        entity.setBooksCount(10);
        entity.setBiography("Великий поет");
        entity.setAlive(false);

        Author author = EntityMapper.toAuthor(entity);
        assertNotNull(author);
        assertEquals("Тарас Шевченко", author.getName());
        assertEquals("Україна", author.getCountry());
        assertEquals(1814, author.getBirthYear());
    }

    @Test
    public void testNullAuthorEntityReturnsNull() {
        assertNull(EntityMapper.toAuthor(null));
    }

    @Test
    public void testReviewEntityToReview() {
        ReviewEntity entity = new ReviewEntity();
        entity.setId(1);
        entity.setBookId(5);
        entity.setReviewerName("Іван");
        entity.setText("Чудова книга!");
        entity.setScore(5);
        entity.setCreatedAt(1000000L);
        entity.setRecommended(true);

        Review review = EntityMapper.toReview(entity);
        assertNotNull(review);
        assertEquals("Іван", review.getReviewerName());
        assertEquals("Чудова книга!", review.getText());
        assertEquals(5, review.getScore());
        assertTrue(review.isRecommended());
    }

    @Test
    public void testNullReviewEntityReturnsNull() {
        assertNull(EntityMapper.toReview(null));
    }
}
