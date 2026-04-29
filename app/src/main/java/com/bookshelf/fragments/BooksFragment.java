package com.bookshelf.fragments;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.AddBookActivity;
import com.bookshelf.BookDetailActivity;
import com.bookshelf.R;
import com.bookshelf.adapters.BookAdapter;
import com.bookshelf.models.Book;
import com.bookshelf.viewmodel.BookViewModel;
import com.bookshelf.websocket.ConnectionState;
import com.google.android.material.button.MaterialButton;

/**
 * Фрагмент "Список книг" — відображає колекцію книг з локального сховища (Room).
 *
 * Практична 2: дані з ViewModel/Repository (Room DB), LiveData для реактивного оновлення.
 * Практична 3: WebSocket-статус з'єднання, real-time оновлення списку від WS-подій.
 */
public class BooksFragment extends Fragment implements BookAdapter.OnBookClickListener {

    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private BookViewModel bookViewModel;
    private View wsStatusDot;
    private TextView wsStatusText;
    private TextView wsLastEvent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_books, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Налаштування RecyclerView
        recyclerView = view.findViewById(R.id.recycler_books);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BookAdapter(new java.util.ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        // WebSocket UI елементи (Практична 3)
        wsStatusDot = view.findViewById(R.id.ws_status_dot);
        wsStatusText = view.findViewById(R.id.ws_status_text);
        wsLastEvent = view.findViewById(R.id.ws_last_event);

        // Отримуємо ViewModel
        bookViewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        // Підписуємось на LiveData — список книг оновлюється автоматично
        bookViewModel.getAllBooks().observe(getViewLifecycleOwner(), bookEntities -> {
            adapter.updateList(bookEntities);
        });

        // Практична 3: підписуємось на стан WebSocket-з'єднання
        bookViewModel.getConnectionState().observe(getViewLifecycleOwner(), this::updateWsStatus);

        // Практична 3: підписуємось на останню WS-подію
        bookViewModel.getLastEvent().observe(getViewLifecycleOwner(), event -> {
            if (event != null && event.getMessage() != null) {
                wsLastEvent.setText(event.getMessage());
            }
        });

        // Підключаємось до WebSocket при відкритті екрану
        bookViewModel.connectWebSocket();

        // Кнопка "Додати книгу"
        MaterialButton btnAdd = view.findViewById(R.id.btn_add_book);
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddBookActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Відключаємось від WebSocket при виході з екрану
        bookViewModel.disconnectWebSocket();
    }

    /**
     * Оновити індикатор стану WebSocket-з'єднання.
     */
    private void updateWsStatus(ConnectionState state) {
        if (getContext() == null) return;

        int color;
        String text;

        switch (state) {
            case CONNECTED:
                color = ContextCompat.getColor(getContext(), R.color.green);
                text = getString(R.string.ws_connected);
                break;
            case CONNECTING:
                color = ContextCompat.getColor(getContext(), R.color.star_yellow);
                text = getString(R.string.ws_connecting);
                break;
            case RECONNECTING:
                color = ContextCompat.getColor(getContext(), R.color.accent);
                text = getString(R.string.ws_reconnecting);
                break;
            default:
                color = ContextCompat.getColor(getContext(), R.color.grey_text);
                text = getString(R.string.ws_disconnected);
                break;
        }

        // Оновлюємо кольоровий індикатор
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        wsStatusDot.setBackground(dot);

        wsStatusText.setText(text);
        wsStatusText.setTextColor(color);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(getActivity(), BookDetailActivity.class);
        intent.putExtra("book_id", book.getId());
        startActivity(intent);
    }
}
