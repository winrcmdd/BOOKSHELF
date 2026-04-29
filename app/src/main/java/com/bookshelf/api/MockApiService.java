package com.bookshelf.api;

import android.os.Handler;
import android.os.Looper;

import com.bookshelf.db.AuthorEntity;
import com.bookshelf.db.BookEntity;
import com.bookshelf.db.ReviewEntity;
import com.bookshelf.models.SyncStatus;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Мок-сервіс API — імітує мережеві виклики до сервера (Практична 2).
 *
 * Оскільки реального сервера ще немає, цей клас повертає
 * захардкоджені дані з затримкою (800 мс), імітуючи мережевий запит.
 *
 * Реалізує ті самі ендпоінти, що описані в BookShelfApi:
 *   - GET /books          → fetchBooks()
 *   - GET /books/{id}     → fetchBookById()
 *   - POST /books         → createBook()
 *   - DELETE /books/{id}  → deleteBook()
 *   - GET /authors        → fetchAuthors()
 *   - GET /books/{id}/reviews → fetchReviewsForBook()
 */
public class MockApiService {

    private static final long NETWORK_DELAY_MS = 800; // імітація затримки мережі

    /**
     * Callback для отримання результату асинхронного виклику.
     */
    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());

    // ==================== BOOKS ====================

    /**
     * GET /books — отримати список усіх книг з "сервера".
     * Імітує мережевий запит із затримкою.
     */
    public void fetchBooks(ApiCallback<List<BookEntity>> callback) {
        new Thread(() -> {
            try {
                Thread.sleep(NETWORK_DELAY_MS);
                List<BookEntity> books = createMockBooks();
                handler.post(() -> callback.onSuccess(books));
            } catch (InterruptedException e) {
                handler.post(() -> callback.onError("Помилка мережі: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * GET /books/{id} — отримати одну книгу з "сервера".
     */
    public void fetchBookById(int bookId, ApiCallback<BookEntity> callback) {
        new Thread(() -> {
            try {
                Thread.sleep(NETWORK_DELAY_MS);
                List<BookEntity> books = createMockBooks();
                BookEntity found = null;
                for (BookEntity b : books) {
                    if (b.getId() == bookId) {
                        found = b;
                        break;
                    }
                }
                BookEntity result = found;
                handler.post(() -> {
                    if (result != null) {
                        callback.onSuccess(result);
                    } else {
                        callback.onError("Книгу не знайдено (id=" + bookId + ")");
                    }
                });
            } catch (InterruptedException e) {
                handler.post(() -> callback.onError("Помилка мережі: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * POST /books — створити книгу на "сервері".
     * Повертає ту саму книгу зі статусом SYNCED.
     */
    public void createBook(BookEntity book, ApiCallback<BookEntity> callback) {
        new Thread(() -> {
            try {
                Thread.sleep(NETWORK_DELAY_MS);
                book.setSyncStatus(SyncStatus.SYNCED.name());
                handler.post(() -> callback.onSuccess(book));
            } catch (InterruptedException e) {
                handler.post(() -> callback.onError("Помилка мережі: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * DELETE /books/{id} — видалити книгу на "сервері".
     */
    public void deleteBook(int bookId, ApiCallback<Void> callback) {
        new Thread(() -> {
            try {
                Thread.sleep(NETWORK_DELAY_MS);
                handler.post(() -> callback.onSuccess(null));
            } catch (InterruptedException e) {
                handler.post(() -> callback.onError("Помилка мережі: " + e.getMessage()));
            }
        }).start();
    }

    // ==================== AUTHORS ====================

    /**
     * GET /authors — отримати список усіх авторів з "сервера".
     */
    public void fetchAuthors(ApiCallback<List<AuthorEntity>> callback) {
        new Thread(() -> {
            try {
                Thread.sleep(NETWORK_DELAY_MS);
                List<AuthorEntity> authors = createMockAuthors();
                handler.post(() -> callback.onSuccess(authors));
            } catch (InterruptedException e) {
                handler.post(() -> callback.onError("Помилка мережі: " + e.getMessage()));
            }
        }).start();
    }

    // ==================== REVIEWS ====================

    /**
     * GET /books/{id}/reviews — отримати відгуки для книги з "сервера".
     */
    public void fetchReviewsForBook(int bookId, ApiCallback<List<ReviewEntity>> callback) {
        new Thread(() -> {
            try {
                Thread.sleep(NETWORK_DELAY_MS);
                List<ReviewEntity> allReviews = createMockReviews();
                List<ReviewEntity> filtered = new ArrayList<>();
                for (ReviewEntity r : allReviews) {
                    if (r.getBookId() == bookId) {
                        filtered.add(r);
                    }
                }
                handler.post(() -> callback.onSuccess(filtered));
            } catch (InterruptedException e) {
                handler.post(() -> callback.onError("Помилка мережі: " + e.getMessage()));
            }
        }).start();
    }

    // ==================== MOCK DATA ====================

    private long createDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private List<BookEntity> createMockBooks() {
        List<BookEntity> list = new ArrayList<>();
        list.add(makeBook(1, "Кобзар", "Тарас Шевченко", 304, 4.8, true,
                createDate(1840, 1, 1), "Збірка поезій Тараса Шевченка."));
        list.add(makeBook(2, "Тіні забутих предків", "Михайло Коцюбинський", 176, 4.5, true,
                createDate(1911, 3, 15), "Повість про кохання Івана та Марічки."));
        list.add(makeBook(3, "Місто", "Валер'ян Підмогильний", 320, 4.3, false,
                createDate(1928, 6, 10), "Роман про Степана Радченка у Києві."));
        list.add(makeBook(4, "Лісова пісня", "Леся Українка", 128, 4.7, true,
                createDate(1911, 7, 20), "Драма-феєрія про кохання Мавки та Лукаша."));
        list.add(makeBook(5, "Захар Беркут", "Іван Франко", 224, 4.2, false,
                createDate(1883, 1, 1), "Історична повість про карпатську громаду."));
        list.add(makeBook(6, "Тигролови", "Іван Багряний", 288, 4.6, true,
                createDate(1944, 5, 1), "Пригодницький роман про втечу з табору."));
        return list;
    }

    private BookEntity makeBook(int id, String title, String author, int pages,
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

    private List<AuthorEntity> createMockAuthors() {
        List<AuthorEntity> list = new ArrayList<>();
        list.add(makeAuthor(1, "Тарас Шевченко", "Україна", 1814, 12,
                "Великий український поет.", false));
        list.add(makeAuthor(2, "Леся Українка", "Україна", 1871, 8,
                "Видатна українська поетеса.", false));
        list.add(makeAuthor(3, "Іван Франко", "Україна", 1856, 15,
                "Видатний український письменник.", false));
        list.add(makeAuthor(4, "Михайло Коцюбинський", "Україна", 1864, 6,
                "Класик української літератури.", false));
        list.add(makeAuthor(5, "Іван Багряний", "Україна", 1906, 9,
                "Український письменник та громадський діяч.", false));
        return list;
    }

    private AuthorEntity makeAuthor(int id, String name, String country, int birthYear,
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

    private List<ReviewEntity> createMockReviews() {
        List<ReviewEntity> list = new ArrayList<>();
        list.add(makeReview(1, 1, "Олена К.", "Неймовірна збірка!", 5, createDate(2024, 3, 15), true));
        list.add(makeReview(2, 1, "Андрій М.", "Класика, яку потрібно перечитувати.", 5, createDate(2024, 5, 20), true));
        list.add(makeReview(3, 2, "Марія Л.", "Дуже атмосферна повість.", 4, createDate(2024, 1, 10), true));
        list.add(makeReview(4, 2, "Петро В.", "Книга ще краща за фільм!", 5, createDate(2024, 4, 5), true));
        list.add(makeReview(5, 3, "Ірина С.", "Актуальний роман навіть сьогодні.", 4, createDate(2024, 2, 28), true));
        list.add(makeReview(6, 4, "Дмитро Н.", "Найкрасивіший твір.", 5, createDate(2024, 6, 1), true));
        list.add(makeReview(7, 4, "Катерина Б.", "Зараз зрозуміла набагато глибше.", 4, createDate(2024, 7, 12), true));
        list.add(makeReview(8, 6, "Сергій Т.", "Читається на одному подиху.", 5, createDate(2024, 8, 3), true));
        list.add(makeReview(9, 6, "Наталія Р.", "Сильний твір про волю до свободи.", 4, createDate(2024, 9, 18), true));
        return list;
    }

    private ReviewEntity makeReview(int id, int bookId, String name, String text,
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
