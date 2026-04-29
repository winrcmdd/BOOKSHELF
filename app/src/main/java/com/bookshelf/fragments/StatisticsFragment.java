package com.bookshelf.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bookshelf.R;
import com.bookshelf.db.AppDatabase;
import com.bookshelf.db.BookEntity;
import com.bookshelf.db.BookDao;
import com.bookshelf.viewmodel.BookViewModel;
import com.bookshelf.websocket.SocketManager;
import com.bookshelf.websocket.WebSocketEvent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Екран "Статистика" (Практична 3 — новий екран №1).
 *
 * Відображає:
 * - Загальну кількість книг, прочитаних/непрочитаних
 * - Середній рейтинг, загальну кількість сторінок
 * - Real-time лог WebSocket-подій (оновлюється автоматично)
 *
 * Статистика оновлюється реактивно через LiveData —
 * при додаванні/видаленні книги цифри змінюються автоматично.
 */
public class StatisticsFragment extends Fragment {

    private TextView statTotalBooks;
    private TextView statReadBooks;
    private TextView statUnreadBooks;
    private TextView statAvgRating;
    private TextView statTotalPages;
    private TextView statWsLog;

    private BookViewModel bookViewModel;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final StringBuilder wsLogBuilder = new StringBuilder();
    private int wsEventCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Знаходимо UI елементи
        statTotalBooks = view.findViewById(R.id.stat_total_books);
        statReadBooks = view.findViewById(R.id.stat_read_books);
        statUnreadBooks = view.findViewById(R.id.stat_unread_books);
        statAvgRating = view.findViewById(R.id.stat_avg_rating);
        statTotalPages = view.findViewById(R.id.stat_total_pages);
        statWsLog = view.findViewById(R.id.stat_ws_log);

        bookViewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        // Підписуємось на список книг — при зміні перераховуємо статистику
        bookViewModel.getAllBooks().observe(getViewLifecycleOwner(), books -> {
            if (books == null) return;

            int total = books.size();
            int read = 0;
            for (BookEntity book : books) {
                if (book.isRead()) read++;
            }
            int unread = total - read;

            statTotalBooks.setText(String.valueOf(total));
            statReadBooks.setText(String.valueOf(read));
            statUnreadBooks.setText(String.valueOf(unread));

            // Обчислюємо середній рейтинг та загальні сторінки
            executor.execute(() -> {
                BookDao dao = AppDatabase.getInstance(requireActivity().getApplication()).bookDao();
                double avgRating = dao.getAverageRating();
                int totalPages = dao.getTotalPages();

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        statAvgRating.setText(String.format(Locale.getDefault(), "%.1f ★", avgRating));
                        statTotalPages.setText(String.valueOf(totalPages));
                    });
                }
            });
        });

        // Підписуємось на WebSocket-події — real-time лог
        bookViewModel.getLastEvent().observe(getViewLifecycleOwner(), event -> {
            if (event == null) return;
            appendWsLog(event);
        });

        // Підключаємо WebSocket (якщо ще не підключений)
        bookViewModel.connectWebSocket();
    }

    /**
     * Додати подію до real-time логу.
     */
    private void appendWsLog(WebSocketEvent event) {
        wsEventCount++;
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        String time = sdf.format(new Date(event.getTimestamp()));

        String icon;
        switch (event.getType()) {
            case WebSocketEvent.TYPE_BOOK_ADDED: icon = "📗"; break;
            case WebSocketEvent.TYPE_RATING_CHANGED: icon = "⭐"; break;
            case WebSocketEvent.TYPE_BOOK_UPDATED: icon = "📝"; break;
            case WebSocketEvent.TYPE_BOOK_DELETED: icon = "🗑"; break;
            default: icon = "📨"; break;
        }

        // Додаємо на початок (нові зверху)
        String entry = icon + " [" + time + "] " + event.getMessage() + "\n";
        wsLogBuilder.insert(0, entry);

        // Обмежуємо лог до 15 записів
        String[] lines = wsLogBuilder.toString().split("\n");
        if (lines.length > 15) {
            wsLogBuilder.setLength(0);
            for (int i = 0; i < 15; i++) {
                wsLogBuilder.append(lines[i]).append("\n");
            }
        }

        statWsLog.setText(wsLogBuilder.toString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
