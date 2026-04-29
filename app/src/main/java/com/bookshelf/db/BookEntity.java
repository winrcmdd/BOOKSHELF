package com.bookshelf.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.bookshelf.models.SyncStatus;

/**
 * Room Entity "Книга" — таблиця books у локальній базі даних.
 * Зберігає всі поля моделі Book + syncStatus для offline-first стратегії.
 */
@Entity(tableName = "books")
public class BookEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String author;
    private int pageCount;
    private double rating;
    private boolean isRead;
    private long publishDate;   // зберігаємо як timestamp (мілісекунди)
    private String description;
    private String syncStatus;  // SYNCED, PENDING, ERROR

    public BookEntity() {
        this.syncStatus = SyncStatus.SYNCED.name();
    }

    // --- Геттери ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPageCount() { return pageCount; }
    public double getRating() { return rating; }
    public boolean isRead() { return isRead; }
    public long getPublishDate() { return publishDate; }
    public String getDescription() { return description; }
    public String getSyncStatus() { return syncStatus; }

    // --- Сеттери ---
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }
    public void setRating(double rating) { this.rating = rating; }
    public void setRead(boolean read) { isRead = read; }
    public void setPublishDate(long publishDate) { this.publishDate = publishDate; }
    public void setDescription(String description) { this.description = description; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }
}
