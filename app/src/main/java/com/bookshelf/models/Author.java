package com.bookshelf.models;

import java.io.Serializable;

/**
 * Модель "Автор" — представляє автора книги.
 * Зберігає інформацію про ім'я, країну, кількість написаних книг,
 * біографію та статус (живий/помер).
 */
public class Author implements Serializable {

    // Унікальний ідентифікатор автора (число)
    private int id;

    // Повне ім'я автора (рядок)
    private String name;

    // Країна походження автора (рядок)
    private String country;

    // Рік народження автора (число)
    private int birthYear;

    // Кількість написаних книг (число)
    private int booksCount;

    // Коротка біографія автора (рядок)
    private String biography;

    // Чи живий автор на даний момент (булеве значення)
    private boolean isAlive;

    /**
     * Конструктор для створення об'єкта Author.
     *
     * @param id         унікальний ідентифікатор
     * @param name       повне ім'я
     * @param country    країна
     * @param birthYear  рік народження
     * @param booksCount кількість книг
     * @param biography  біографія
     * @param isAlive    чи живий
     */
    public Author(int id, String name, String country, int birthYear,
                  int booksCount, String biography, boolean isAlive) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.birthYear = birthYear;
        this.booksCount = booksCount;
        this.biography = biography;
        this.isAlive = isAlive;
    }

    // --- Геттери ---

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public int getBirthYear() {
        return birthYear;
    }

    public int getBooksCount() {
        return booksCount;
    }

    public String getBiography() {
        return biography;
    }

    public boolean isAlive() {
        return isAlive;
    }

    // --- Сеттери ---

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setBirthYear(int birthYear) {
        this.birthYear = birthYear;
    }

    public void setBooksCount(int booksCount) {
        this.booksCount = booksCount;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    /**
     * Повертає інформацію про автора у форматі "Ім'я (Країна, рік)"
     */
    public String getShortInfo() {
        return name + " (" + country + ", " + birthYear + ")";
    }
}
