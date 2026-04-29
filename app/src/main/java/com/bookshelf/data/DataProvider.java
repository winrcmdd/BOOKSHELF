package com.bookshelf.data;

import com.bookshelf.models.Author;
import com.bookshelf.models.Book;
import com.bookshelf.models.Review;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Клас-провайдер фіктивних (hardcoded) даних для застосунку.
 * Містить списки книг, авторів та відгуків для демонстрації роботи UI.
 * У реальному застосунку дані завантажувались би з бази даних або API.
 */
public class DataProvider {

    private static List<Book> books;
    private static List<Author> authors;
    private static List<Review> reviews;

    /**
     * Повертає список усіх книг
     */
    public static List<Book> getBooks() {
        if (books == null) {
            books = createBooks();
        }
        return books;
    }

    /**
     * Повертає список усіх авторів
     */
    public static List<Author> getAuthors() {
        if (authors == null) {
            authors = createAuthors();
        }
        return authors;
    }

    /**
     * Повертає список усіх відгуків
     */
    public static List<Review> getReviews() {
        if (reviews == null) {
            reviews = createReviews();
        }
        return reviews;
    }

    /**
     * Повертає книгу за її ідентифікатором
     */
    public static Book getBookById(int id) {
        for (Book book : getBooks()) {
            if (book.getId() == id) {
                return book;
            }
        }
        return null;
    }

    /**
     * Повертає відгуки для конкретної книги
     */
    public static List<Review> getReviewsForBook(int bookId) {
        List<Review> result = new ArrayList<>();
        for (Review review : getReviews()) {
            if (review.getBookId() == bookId) {
                result.add(review);
            }
        }
        return result;
    }

    /**
     * Повертає кількість прочитаних книг
     */
    public static int getReadBooksCount() {
        int count = 0;
        for (Book book : getBooks()) {
            if (book.isRead()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Додає нову книгу до списку
     */
    public static void addBook(Book book) {
        getBooks().add(book);
    }

    /**
     * Повертає наступний вільний ID для книги
     */
    public static int getNextBookId() {
        int maxId = 0;
        for (Book book : getBooks()) {
            if (book.getId() > maxId) {
                maxId = book.getId();
            }
        }
        return maxId + 1;
    }

    // --- Створення фіктивних даних ---

    private static Date createDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day);
        return cal.getTime();
    }

    private static List<Book> createBooks() {
        List<Book> list = new ArrayList<>();

        list.add(new Book(1, "Кобзар", "Тарас Шевченко", 304,
                4.8, true, createDate(1840, 1, 1),
                "Збірка поезій Тараса Шевченка, що стала символом української літератури. " +
                "Містить найвідоміші твори поета, які вплинули на формування національної свідомості."));

        list.add(new Book(2, "Тіні забутих предків", "Михайло Коцюбинський", 176,
                4.5, true, createDate(1911, 3, 15),
                "Повість про кохання Івана та Марічки на тлі гуцульського побуту. " +
                "Один з найвідоміших творів української літератури, екранізований Сергієм Параджановим."));

        list.add(new Book(3, "Місто", "Валер'ян Підмогильний", 320,
                4.3, false, createDate(1928, 6, 10),
                "Роман про молодого селянина Степана Радченка, який приїжджає до Києва " +
                "і поступово стає міською людиною. Класика українського модернізму."));

        list.add(new Book(4, "Лісова пісня", "Леся Українка", 128,
                4.7, true, createDate(1911, 7, 20),
                "Драма-феєрія про кохання лісової німфи Мавки та людини Лукаша. " +
                "Один з найвідоміших творів Лесі Українки, сповнений символізму та поезії."));

        list.add(new Book(5, "Захар Беркут", "Іван Франко", 224,
                4.2, false, createDate(1883, 1, 1),
                "Історична повість про боротьбу карпатської громади проти монгольської навали. " +
                "Твір оспівує силу народного духу та єдності."));

        list.add(new Book(6, "Тигролови", "Іван Багряний", 288,
                4.6, true, createDate(1944, 5, 1),
                "Пригодницький роман про втечу політв'язня Григорія Многогрішного з радянського табору. " +
                "Захоплива історія виживання у тайзі."));

        return list;
    }

    private static List<Author> createAuthors() {
        List<Author> list = new ArrayList<>();

        list.add(new Author(1, "Тарас Шевченко", "Україна", 1814, 12,
                "Великий український поет, художник і мислитель. Засновник нової української " +
                "літератури та національної літературної мови. Автор 'Кобзаря'.",
                false));

        list.add(new Author(2, "Леся Українка", "Україна", 1871, 8,
                "Видатна українська поетеса, драматург та перекладачка. Авторка 'Лісової пісні', " +
                "'Боярині' та багатьох інших творів. Одна з найвидатніших постатей української культури.",
                false));

        list.add(new Author(3, "Іван Франко", "Україна", 1856, 15,
                "Видатний український письменник, поет, публіцист, перекладач та громадський діяч. " +
                "Автор 'Захара Беркута', 'Перехресних стежок' та тисяч інших творів.",
                false));

        list.add(new Author(4, "Михайло Коцюбинський", "Україна", 1864, 6,
                "Класик української літератури, майстер психологічної прози. " +
                "Автор повістей 'Тіні забутих предків', 'Fata morgana' та інших.",
                false));

        list.add(new Author(5, "Іван Багряний", "Україна", 1906, 9,
                "Український письменник, поет та громадський діяч. Автор романів 'Тигролови' " +
                "та 'Сад Гетсиманський'. Номінант на Нобелівську премію з літератури.",
                false));

        return list;
    }

    private static List<Review> createReviews() {
        List<Review> list = new ArrayList<>();

        // Відгуки до "Кобзар" (bookId = 1)
        list.add(new Review(1, 1, "Олена К.",
                "Неймовірна збірка! Кожен вірш торкається душі. Обов'язково до прочитання.",
                5, createDate(2024, 3, 15), true));

        list.add(new Review(2, 1, "Андрій М.",
                "Класика, яку потрібно перечитувати. З кожним разом відкриваєш щось нове.",
                5, createDate(2024, 5, 20), true));

        // Відгуки до "Тіні забутих предків" (bookId = 2)
        list.add(new Review(3, 2, "Марія Л.",
                "Дуже атмосферна повість. Гуцульський колорит передано чудово.",
                4, createDate(2024, 1, 10), true));

        list.add(new Review(4, 2, "Петро В.",
                "Прочитав після перегляду фільму. Книга ще краща!",
                5, createDate(2024, 4, 5), true));

        // Відгуки до "Місто" (bookId = 3)
        list.add(new Review(5, 3, "Ірина С.",
                "Актуальний роман навіть сьогодні. Тема переїзду до міста не застаріла.",
                4, createDate(2024, 2, 28), true));

        // Відгуки до "Лісова пісня" (bookId = 4)
        list.add(new Review(6, 4, "Дмитро Н.",
                "Найкрасивіший твір української літератури. Мавка — незабутній образ.",
                5, createDate(2024, 6, 1), true));

        list.add(new Review(7, 4, "Катерина Б.",
                "Читала ще в школі, але зараз зрозуміла набагато глибше.",
                4, createDate(2024, 7, 12), true));

        // Відгуки до "Тигролови" (bookId = 6)
        list.add(new Review(8, 6, "Сергій Т.",
                "Захоплюючий пригодницький роман! Читається на одному подиху.",
                5, createDate(2024, 8, 3), true));

        list.add(new Review(9, 6, "Наталія Р.",
                "Сильний твір про волю до свободи. Рекомендую всім.",
                4, createDate(2024, 9, 18), true));

        return list;
    }
}
