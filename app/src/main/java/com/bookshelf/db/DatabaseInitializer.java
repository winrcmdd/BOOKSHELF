package com.bookshelf.db;

import com.bookshelf.models.SyncStatus;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Ініціалізатор бази даних — заповнює таблиці початковими даними
 * при першому запуску застосунку (аналог колишнього DataProvider).
 *
 * Всі записи отримують syncStatus = SYNCED, оскільки це «серверні» дані.
 */
public class DatabaseInitializer {

    /**
     * Заповнити базу початковими даними, якщо вона порожня.
     * Викликається з фонового потоку.
     */
    public static void populateIfEmpty(AppDatabase db) {
        if (db.bookDao().getTotalBooksCount() == 0) {
            db.bookDao().insertAll(createBooks());
            db.authorDao().insertAll(createAuthors());
            db.reviewDao().insertAll(createReviews());
        }
    }

    private static long createDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private static List<BookEntity> createBooks() {
        List<BookEntity> list = new ArrayList<>();

        list.add(makeBook(1, "Кобзар", "Тарас Шевченко", 304, 4.8, true,
                createDate(1840, 1, 1),
                "Збірка поезій Тараса Шевченка, що стала символом української літератури. " +
                "Містить найвідоміші твори поета, які вплинули на формування національної свідомості."));

        list.add(makeBook(2, "Тіні забутих предків", "Михайло Коцюбинський", 176, 4.5, true,
                createDate(1911, 3, 15),
                "Повість про кохання Івана та Марічки на тлі гуцульського побуту. " +
                "Один з найвідоміших творів української літератури, екранізований Сергієм Параджановим."));

        list.add(makeBook(3, "Місто", "Валер'ян Підмогильний", 320, 4.3, false,
                createDate(1928, 6, 10),
                "Роман про молодого селянина Степана Радченка, який приїжджає до Києва " +
                "і поступово стає міською людиною. Класика українського модернізму."));

        list.add(makeBook(4, "Лісова пісня", "Леся Українка", 128, 4.7, true,
                createDate(1911, 7, 20),
                "Драма-феєрія про кохання лісової німфи Мавки та людини Лукаша. " +
                "Один з найвідоміших творів Лесі Українки, сповнений символізму та поезії."));

        list.add(makeBook(5, "Захар Беркут", "Іван Франко", 224, 4.2, false,
                createDate(1883, 1, 1),
                "Історична повість про боротьбу карпатської громади проти монгольської навали. " +
                "Твір оспівує силу народного духу та єдності."));

        list.add(makeBook(6, "Тигролови", "Іван Багряний", 288, 4.6, true,
                createDate(1944, 5, 1),
                "Пригодницький роман про втечу політв'язня Григорія Многогрішного з радянського табору. " +
                "Захоплива історія виживання у тайзі."));

        return list;
    }

    private static BookEntity makeBook(int id, String title, String author, int pages,
                                        double rating, boolean isRead, long date, String desc) {
        BookEntity b = new BookEntity();
        b.setId(id);
        b.setTitle(title);
        b.setAuthor(author);
        b.setPageCount(pages);
        b.setRating(rating);
        b.setRead(isRead);
        b.setPublishDate(date);
        b.setDescription(desc);
        b.setSyncStatus(SyncStatus.SYNCED.name());
        return b;
    }

    private static List<AuthorEntity> createAuthors() {
        List<AuthorEntity> list = new ArrayList<>();

        list.add(makeAuthor(1, "Тарас Шевченко", "Україна", 1814, 12,
                "Великий український поет, художник і мислитель. Засновник нової української " +
                "літератури та національної літературної мови. Автор 'Кобзаря'.", false));

        list.add(makeAuthor(2, "Леся Українка", "Україна", 1871, 8,
                "Видатна українська поетеса, драматург та перекладачка. Авторка 'Лісової пісні', " +
                "'Боярині' та багатьох інших творів. Одна з найвидатніших постатей української культури.", false));

        list.add(makeAuthor(3, "Іван Франко", "Україна", 1856, 15,
                "Видатний український письменник, поет, публіцист, перекладач та громадський діяч. " +
                "Автор 'Захара Беркута', 'Перехресних стежок' та тисяч інших творів.", false));

        list.add(makeAuthor(4, "Михайло Коцюбинський", "Україна", 1864, 6,
                "Класик української літератури, майстер психологічної прози. " +
                "Автор повістей 'Тіні забутих предків', 'Fata morgana' та інших.", false));

        list.add(makeAuthor(5, "Іван Багряний", "Україна", 1906, 9,
                "Український письменник, поет та громадський діяч. Автор романів 'Тигролови' " +
                "та 'Сад Гетсиманський'. Номінант на Нобелівську премію з літератури.", false));

        return list;
    }

    private static AuthorEntity makeAuthor(int id, String name, String country, int birthYear,
                                            int booksCount, String bio, boolean isAlive) {
        AuthorEntity a = new AuthorEntity();
        a.setId(id);
        a.setName(name);
        a.setCountry(country);
        a.setBirthYear(birthYear);
        a.setBooksCount(booksCount);
        a.setBiography(bio);
        a.setAlive(isAlive);
        a.setSyncStatus(SyncStatus.SYNCED.name());
        return a;
    }

    private static List<ReviewEntity> createReviews() {
        List<ReviewEntity> list = new ArrayList<>();

        list.add(makeReview(1, 1, "Олена К.",
                "Неймовірна збірка! Кожен вірш торкається душі. Обов'язково до прочитання.", 5,
                createDate(2024, 3, 15), true));

        list.add(makeReview(2, 1, "Андрій М.",
                "Класика, яку потрібно перечитувати. З кожним разом відкриваєш щось нове.", 5,
                createDate(2024, 5, 20), true));

        list.add(makeReview(3, 2, "Марія Л.",
                "Дуже атмосферна повість. Гуцульський колорит передано чудово.", 4,
                createDate(2024, 1, 10), true));

        list.add(makeReview(4, 2, "Петро В.",
                "Прочитав після перегляду фільму. Книга ще краща!", 5,
                createDate(2024, 4, 5), true));

        list.add(makeReview(5, 3, "Ірина С.",
                "Актуальний роман навіть сьогодні. Тема переїзду до міста не застаріла.", 4,
                createDate(2024, 2, 28), true));

        list.add(makeReview(6, 4, "Дмитро Н.",
                "Найкрасивіший твір української літератури. Мавка — незабутній образ.", 5,
                createDate(2024, 6, 1), true));

        list.add(makeReview(7, 4, "Катерина Б.",
                "Читала ще в школі, але зараз зрозуміла набагато глибше.", 4,
                createDate(2024, 7, 12), true));

        list.add(makeReview(8, 6, "Сергій Т.",
                "Захоплюючий пригодницький роман! Читається на одному подиху.", 5,
                createDate(2024, 8, 3), true));

        list.add(makeReview(9, 6, "Наталія Р.",
                "Сильний твір про волю до свободи. Рекомендую всім.", 4,
                createDate(2024, 9, 18), true));

        return list;
    }

    private static ReviewEntity makeReview(int id, int bookId, String name, String text,
                                            int score, long date, boolean recommended) {
        ReviewEntity r = new ReviewEntity();
        r.setId(id);
        r.setBookId(bookId);
        r.setReviewerName(name);
        r.setText(text);
        r.setScore(score);
        r.setCreatedAt(date);
        r.setRecommended(recommended);
        r.setSyncStatus(SyncStatus.SYNCED.name());
        return r;
    }
}
