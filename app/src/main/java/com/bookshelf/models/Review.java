package com.bookshelf.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Модель "Відгук" — представляє відгук користувача на книгу.
 * Зберігає ім'я автора відгуку, текст, оцінку, дату створення
 * та ідентифікатор книги, до якої належить відгук.
 */
public class Review implements Serializable {

    // Унікальний ідентифікатор відгуку (число)
    private int id;

    // Ідентифікатор книги, до якої належить відгук (число)
    private int bookId;

    // Ім'я автора відгуку (рядок)
    private String reviewerName;

    // Текст відгуку (рядок)
    private String text;

    // Оцінка від 1 до 5 (число)
    private int score;

    // Дата створення відгуку (дата)
    private Date createdAt;

    // Чи рекомендує автор відгуку цю книгу (булеве значення)
    private boolean isRecommended;

    /**
     * Конструктор для створення об'єкта Review.
     *
     * @param id            унікальний ідентифікатор
     * @param bookId        ідентифікатор книги
     * @param reviewerName  ім'я автора відгуку
     * @param text          текст відгуку
     * @param score         оцінка (1-5)
     * @param createdAt     дата створення
     * @param isRecommended чи рекомендує книгу
     */
    public Review(int id, int bookId, String reviewerName, String text,
                  int score, Date createdAt, boolean isRecommended) {
        this.id = id;
        this.bookId = bookId;
        this.reviewerName = reviewerName;
        this.text = text;
        this.score = score;
        this.createdAt = createdAt;
        this.isRecommended = isRecommended;
    }

    // --- Геттери ---

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public String getText() {
        return text;
    }

    public int getScore() {
        return score;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public boolean isRecommended() {
        return isRecommended;
    }

    // --- Сеттери ---

    public void setId(int id) {
        this.id = id;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setRecommended(boolean recommended) {
        isRecommended = recommended;
    }

    /**
     * Повертає дату відгуку у форматі "dd.MM.yyyy"
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        return sdf.format(createdAt);
    }

    /**
     * Повертає оцінку у вигляді зірочок
     */
    public String getScoreStars() {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < score; i++) {
            stars.append("★");
        }
        for (int i = score; i < 5; i++) {
            stars.append("☆");
        }
        return stars.toString();
    }
}
