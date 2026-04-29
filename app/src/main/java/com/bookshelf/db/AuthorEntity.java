package com.bookshelf.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.bookshelf.models.SyncStatus;

/**
 * Room Entity "Автор" — таблиця authors у локальній базі даних.
 * Зберігає всі поля моделі Author + syncStatus для offline-first стратегії.
 */
@Entity(tableName = "authors")
public class AuthorEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String country;
    private int birthYear;
    private int booksCount;
    private String biography;
    private boolean isAlive;
    private String syncStatus;

    public AuthorEntity() {
        this.syncStatus = SyncStatus.SYNCED.name();
    }

    // --- Геттери ---
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public int getBirthYear() { return birthYear; }
    public int getBooksCount() { return booksCount; }
    public String getBiography() { return biography; }
    public boolean isAlive() { return isAlive; }
    public String getSyncStatus() { return syncStatus; }

    // --- Сеттери ---
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCountry(String country) { this.country = country; }
    public void setBirthYear(int birthYear) { this.birthYear = birthYear; }
    public void setBooksCount(int booksCount) { this.booksCount = booksCount; }
    public void setBiography(String biography) { this.biography = biography; }
    public void setAlive(boolean alive) { isAlive = alive; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }
}
