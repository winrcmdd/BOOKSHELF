package com.bookshelf.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bookshelf.DebugDeepLinkActivity;
import com.bookshelf.R;
import com.bookshelf.SecuritySettingsActivity;
import com.bookshelf.viewmodel.BookViewModel;

/**
 * Фрагмент "Профіль" — відображає інформацію про користувача
 * та статистику бібліотеки з локального сховища (Room).
 * Практична 2: статистика з ViewModel/Repository, не з DataProvider.
 * LiveData забезпечує автоматичне оновлення лічильників.
 *
 * Практична 5: Додано кнопку "Debug Deep Links" для тестування навігації.
 */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Відображаємо статистику з локального сховища (Room)
        TextView tvBooksCount = view.findViewById(R.id.tv_profile_books_count);
        TextView tvReadCount = view.findViewById(R.id.tv_profile_read_count);

        // Отримуємо ViewModel
        BookViewModel bookViewModel = new ViewModelProvider(requireActivity()).get(BookViewModel.class);

        // Підписуємось на LiveData — статистика оновлюється автоматично
        bookViewModel.getAllBooks().observe(getViewLifecycleOwner(), bookEntities -> {
            // Кількість книг з локальної бази
            tvBooksCount.setText(String.valueOf(bookEntities.size()));
            // Кількість прочитаних розраховується з поля isRead
            int readCount = 0;
            for (com.bookshelf.db.BookEntity b : bookEntities) {
                if (b.isRead()) readCount++;
            }
            tvReadCount.setText(String.valueOf(readCount));
        });

        // Кнопка налаштувань безпеки (Практична 4)
        view.findViewById(R.id.btn_security_settings).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), SecuritySettingsActivity.class));
        });

        // Кнопка Debug Deep Links (Практична 5)
        view.findViewById(R.id.btn_debug_deeplinks).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), DebugDeepLinkActivity.class));
        });
    }
}
