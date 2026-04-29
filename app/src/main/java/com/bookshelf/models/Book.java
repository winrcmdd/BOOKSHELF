package com.bookshelf.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Модель "Книга" — представляє книгу у бібліотеці користувача.
 * Містить основну інформацію: назву, автора, кількість сторінок,
 * рейтинг, дату публікації та статус прочитання.
 */
public class Book implements Serializable {

    // Унікальний ідентифікатор книги (число)
    private int id;

    // Назва книги (рядок)
    private String title;

    // Ім'я автора книги (рядок)
    private String author;

    // Кількість сторінок (число)
    private int pageCount;

    // Рейтинг книги від 1.0 до 5.0 (дробове число)
    private double rating;

    // Чи прочитана книга (булеве значення)
    private boolean isRead;

    // Дата публікації книги (дата)
    private Date publishDate;

    // Короткий опис книги (рядок)
    private String description;

    /**
     * Конструктор для створення об'єкта Book.
     *
     * @param id          унікальний ідентифікатор
     * @param title       назва книги
     * @param author      автор книги
     * @param pageCount   кількість сторінок
     * @param rating      рейтинг (1.0 - 5.0)
     * @param isRead      чи прочитана
     * @param publishDate дата публікації
     * @param description опис книги
     */
    public Book(int id, String title, String author, int pageCount,
                double rating, boolean isRead, Date publishDate, String description) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.pageCount = pageCount;
        this.rating = rating;
        this.isRead = isRead;
        this.publishDate = publishDate;
        this.description = description;
    }

    // --- Геттери ---

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getPageCount() {
        return pageCount;
    }

    public double getRating() {
        return rating;
    }

    public boolean isRead() {
        return isRead;
    }

    public Date getPublishDate() {
        return publishDate;
    }

    public String getDescription() {
        return description;
    }

    // --- Сеттери ---

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Повертає дату публікації у форматі "dd.MM.yyyy"
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        return sdf.format(publishDate);
    }

    /**
     * Повертає рейтинг у вигляді зірочок (наприклад "★★★★☆")
     */
    public String getRatingStars() {
        StringBuilder stars = new StringBuilder();
        int fullStars = (int) rating;
        for (int i = 0; i < fullStars; i++) {
            stars.append("★");
        }
        for (int i = fullStars; i < 5; i++) {
            stars.append("☆");
        }
        return stars.toString();
    }
}
