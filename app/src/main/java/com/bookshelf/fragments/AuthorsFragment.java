package com.bookshelf.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.R;
import com.bookshelf.adapters.AuthorAdapter;
import com.bookshelf.db.EntityMapper;
import com.bookshelf.viewmodel.AuthorViewModel;

/**
 * Фрагмент "Автори" — відображає список авторів з локального сховища (Room).
 * Практична 2: дані з ViewModel/Repository, не з DataProvider.
 */
public class AuthorsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_authors, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Налаштування RecyclerView
        RecyclerView recyclerView = view.findViewById(R.id.recycler_authors);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Створюємо адаптер з порожнім списком
        AuthorAdapter adapter = new AuthorAdapter(new java.util.ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Отримуємо ViewModel та підписуємось на LiveData
        AuthorViewModel authorViewModel = new ViewModelProvider(requireActivity()).get(AuthorViewModel.class);
        authorViewModel.getAllAuthors().observe(getViewLifecycleOwner(), authorEntities -> {
            adapter.updateList(EntityMapper.toAuthorList(authorEntities));
        });
    }
}
