package com.bookshelf.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.bookshelf.models.SyncStatus;

/**
 * Room Entity "Відгук" — таблиця reviews у локальній базі даних.
 * Зберігає всі поля моделі Review + syncStatus для offline-first стратегії.
 */
@Entity(tableName = "reviews")
public class ReviewEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int bookId;
    private String reviewerName;
    private String text;
    private int score;
    private long createdAt;     // timestamp
    private boolean isRecommended;
    private String syncStatus;

    public ReviewEntity() {
        this.syncStatus = SyncStatus.SYNCED.name();
    }

    // --- Геттери ---
    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public String getReviewerName() { return reviewerName; }
    public String getText() { return text; }
    public int getScore() { return score; }
    public long getCreatedAt() { return createdAt; }
    public boolean isRecommended() { return isRecommended; }
    public String getSyncStatus() { return syncStatus; }

    // --- Сеттери ---
    public void setId(int id) { this.id = id; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
    public void setText(String text) { this.text = text; }
    public void setScore(int score) { this.score = score; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public void setRecommended(boolean recommended) { isRecommended = recommended; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }
}
