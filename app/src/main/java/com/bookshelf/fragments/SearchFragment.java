package com.bookshelf.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.BookDetailActivity;
import com.bookshelf.R;
import com.bookshelf.adapters.BookAdapter;
import com.bookshelf.db.BookEntity;
import com.bookshelf.models.Book;
import com.bookshelf.viewmodel.BookViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Екран "Пошук книг" (Практична 3 — новий екран №2).
 *
 * Дозволяє шукати книги за назвою або автором.
 * Пошук виконується через Room LIKE-запит.
 * Результати оновлюються реактивно через LiveData.
 */
public class SearchFragment extends Fragment implements BookAdapter.OnBookClickListener {

    private EditText searchInput;
    private RecyclerView searchResults;
    private TextView noResults;
    private BookAdapter adapter;
    private BookViewModel bookViewModel;
    private LiveData<List<BookEntity>> currentSearchLiveData;
    private Observer<List<BookEntity>> searchObserver;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        searchInput = view.findViewById(R.id.search_input);
        searchResults = view.findViewById(R.id.search_results);
        noResults = view.findViewById(R.id.search_no_results);

        // Налаштування RecyclerView
        searchResults.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BookAdapter(new ArrayList<>(), this);
        searchResults.setAdapter(adapter);

        bookViewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        // Спостерігач для результатів пошуку
        searchObserver = books -> {
            if (books == null || books.isEmpty()) {
                noResults.setText(R.string.label_no_results);
                noResults.setVisibility(View.VISIBLE);
                searchResults.setVisibility(View.GONE);
            } else {
                noResults.setVisibility(View.GONE);
                searchResults.setVisibility(View.VISIBLE);
                adapter.updateList(books);
            }
        };

        // Реактивний пошук при введенні тексту
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                performSearch(query);
            }
        });
    }

    /**
     * Виконати пошук книг.
     * Відписуємось від попереднього LiveData і підписуємось на новий.
     */
    private void performSearch(String query) {
        // Відписуємось від попереднього пошуку
        if (currentSearchLiveData != null) {
            currentSearchLiveData.removeObserver(searchObserver);
        }

        if (query.isEmpty()) {
            // Показуємо підказку
            noResults.setText(R.string.label_search_hint);
            noResults.setVisibility(View.VISIBLE);
            searchResults.setVisibility(View.GONE);
            adapter.updateList(new ArrayList<>());
            return;
        }

        // Виконуємо пошук через ViewModel → Repository → Room
        currentSearchLiveData = bookViewModel.searchBooks(query);
        currentSearchLiveData.observe(getViewLifecycleOwner(), searchObserver);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(getActivity(), BookDetailActivity.class);
        intent.putExtra("book_id", book.getId());
        startActivity(intent);
    }
}
