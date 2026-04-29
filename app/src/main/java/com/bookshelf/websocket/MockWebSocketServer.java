package com.bookshelf.websocket;

import android.util.Log;

import com.bookshelf.db.BookEntity;
import com.bookshelf.models.SyncStatus;
import com.google.gson.Gson;

import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Заглушка WebSocket-сервера (Практична 3).
 *
 * Оскільки реального WS-сервера немає, цей клас імітує
 * вхідні повідомлення з інтервалом 3-5 секунд.
 *
 * Генерує випадкові події:
 * - BOOK_ADDED — нова книга додана іншим користувачем
 * - RATING_CHANGED — рейтинг книги змінився
 * - BOOK_UPDATED — книга оновлена
 */
public class MockWebSocketServer {

    private static final String TAG = "MockWebSocketServer";
    private Timer timer;
    private final Gson gson = new Gson();
    private final Random random = new Random();
    private boolean isRunning = false;

    // Тестові дані для генерації подій
    private final String[] bookTitles = {
            "Новий бестселер 2025", "Програмування для всіх",
            "Історія України", "Штучний інтелект",
            "Космічна одіссея", "Мистецтво коду"
    };

    private final String[] authors = {
            "Олександр Коваль", "Марія Шевченко",
            "Андрій Бондар", "Тарас Литвин",
            "Ірина Франко", "Дмитро Павлюк"
    };

    private final String[] descriptions = {
            "Захоплива книга про сучасні технології та їх вплив на суспільство.",
            "Глибоке дослідження історичних подій та їх наслідків.",
            "Практичний посібник для початківців та досвідчених розробників.",
            "Фантастична пригода у далекому космосі.",
            "Філософські роздуми про майбутнє людства.",
            "Детективна історія з несподіваною розв'язкою."
    };

    /**
     * Інтерфейс для отримання повідомлень від мок-сервера.
     */
    public interface OnMessageListener {
        void onMessage(String jsonMessage);
    }

    /**
     * Запустити мок-сервер.
     * Генерує випадкові WS-події кожні 3-5 секунд.
     *
     * @param listener слухач вхідних повідомлень
     */
    public void start(OnMessageListener listener) {
        if (isRunning) {
            Log.w(TAG, "Mock server already running");
            return;
        }

        isRunning = true;
        timer = new Timer("MockWebSocketServer", true);

        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!isRunning) return;

                // Генеруємо випадкову подію
                String jsonEvent = generateRandomEvent();
                Log.d(TAG, "Mock WS sending: " + jsonEvent);

                if (listener != null) {
                    listener.onMessage(jsonEvent);
                }
            }
        }, 3000, 3000 + random.nextInt(2000)); // Інтервал 3-5 секунд

        Log.d(TAG, "Mock WebSocket server started");
    }

    /**
     * Зупинити мок-сервер.
     */
    public void stop() {
        isRunning = false;
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        Log.d(TAG, "Mock WebSocket server stopped");
    }

    /** Чи працює сервер */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Генерує випадкову WebSocket-подію у форматі JSON.
     */
    private String generateRandomEvent() {
        WebSocketEvent event = new WebSocketEvent();
        int eventType = random.nextInt(3);

        switch (eventType) {
            case 0: // BOOK_ADDED
                event.setType(WebSocketEvent.TYPE_BOOK_ADDED);
                event.setBook(generateRandomBook());
                event.setMessage("Користувач додав нову книгу: " + event.getBook().getTitle());
                break;

            case 1: // RATING_CHANGED
                event.setType(WebSocketEvent.TYPE_RATING_CHANGED);
                BookEntity ratedBook = generateRandomBook();
                ratedBook.setRating(1.0 + random.nextDouble() * 4.0); // 1.0 - 5.0
                event.setBook(ratedBook);
                event.setMessage("Рейтинг книги \"" + ratedBook.getTitle() + "\" змінився на " +
                        String.format("%.1f", ratedBook.getRating()));
                break;

            case 2: // BOOK_UPDATED
                event.setType(WebSocketEvent.TYPE_BOOK_UPDATED);
                event.setBook(generateRandomBook());
                event.setMessage("Книга \"" + event.getBook().getTitle() + "\" оновлена");
                break;
        }

        return gson.toJson(event);
    }

    /**
     * Генерує випадкову книгу для тестових подій.
     */
    private BookEntity generateRandomBook() {
        BookEntity book = new BookEntity();
        int idx = random.nextInt(bookTitles.length);
        book.setId(100 + random.nextInt(900)); // ID 100-999
        book.setTitle(bookTitles[idx]);
        book.setAuthor(authors[idx]);
        book.setPageCount(100 + random.nextInt(500));
        book.setRating(Math.round((1.0 + random.nextDouble() * 4.0) * 10.0) / 10.0);
        book.setRead(random.nextBoolean());
        book.setPublishDate(System.currentTimeMillis() - (long)(random.nextInt(365) * 86400000L));
        book.setDescription(descriptions[idx]);
        book.setSyncStatus(SyncStatus.SYNCED.name());
        return book;
    }
}
