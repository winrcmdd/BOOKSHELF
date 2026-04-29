package com.bookshelf;

import com.bookshelf.db.ReviewEntity;
import com.bookshelf.models.SyncStatus;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Тести для ReviewEntity — перевірка створення та полів.
 */
public class ReviewEntityTest {

    private ReviewEntity review;

    @Before
    public void setUp() {
        review = new ReviewEntity();
        review.setId(1);
        review.setBookId(5);
        review.setReviewerName("Олена");
        review.setText("Дуже цікава книга!");
        review.setScore(5);
        review.setCreatedAt(System.currentTimeMillis());
        review.setRecommended(true);
    }

    @Test
    public void testReviewCreation() {
        assertNotNull(review);
        assertEquals(1, review.getId());
        assertEquals(5, review.getBookId());
    }

    @Test
    public void testReviewFields() {
        assertEquals("Олена", review.getReviewerName());
        assertEquals("Дуже цікава книга!", review.getText());
        assertEquals(5, review.getScore());
        assertTrue(review.isRecommended());
    }

    @Test
    public void testReviewDefaultSyncStatus() {
        ReviewEntity newReview = new ReviewEntity();
        assertEquals(SyncStatus.SYNCED.name(), newReview.getSyncStatus());
    }

    @Test
    public void testReviewNotRecommended() {
        review.setRecommended(false);
        assertFalse(review.isRecommended());
    }

    @Test
    public void testReviewScoreBoundary() {
        review.setScore(1);
        assertEquals(1, review.getScore());
        review.setScore(10);
        assertEquals(10, review.getScore());
    }
}
