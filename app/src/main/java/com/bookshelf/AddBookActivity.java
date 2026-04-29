package com.bookshelf;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.db.BookEntity;
import com.bookshelf.models.SyncStatus;
import com.bookshelf.viewmodel.BookViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import androidx.lifecycle.ViewModelProvider;

import java.util.Date;

/**
 * Активність "Додати книгу" — форма для створення нової книги.
 *
 * Практична 2: створює BookEntity та зберігає через ViewModel/Repository
 * у локальну базу (Room) зі статусом PENDING.
 * Нова книга одразу з'являється у списку через LiveData.
 */
public class AddBookActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        // Налаштування кнопки "назад" у toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar_add);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Отримуємо посилання на поля форми
        TextInputEditText etTitle = findViewById(R.id.et_title);
        TextInputEditText etAuthor = findViewById(R.id.et_author);
        TextInputEditText etPages = findViewById(R.id.et_pages);
        TextInputEditText etDescription = findViewById(R.id.et_description);
        MaterialButton btnSave = findViewById(R.id.btn_save);

        // Обробка натискання кнопки "Зберегти"
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String pagesStr = etPages.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            // Валідація полів
            if (title.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Заповніть назву та автора", Toast.LENGTH_SHORT).show();
                return;
            }

            int pages = 0;
            if (!pagesStr.isEmpty()) {
                try {
                    pages = Integer.parseInt(pagesStr);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Невірна кількість сторінок", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Створюємо BookEntity для збереження в локальну базу (Room)
            BookEntity newBook = new BookEntity();
            // ID генерується автоматично (autoGenerate = true)
            newBook.setTitle(title);
            newBook.setAuthor(author);
            newBook.setPageCount(pages);
            newBook.setRating(0.0);
            newBook.setRead(false);
            newBook.setPublishDate(new Date().getTime());
            newBook.setDescription(description);
            newBook.setSyncStatus(SyncStatus.PENDING.name());

            // Зберігаємо через ViewModel → Repository → Room DB
            BookViewModel viewModel = new ViewModelProvider(this).get(BookViewModel.class);
            viewModel.insertBook(newBook);

            Toast.makeText(this, "Книгу \"" + title + "\" додано!", Toast.LENGTH_SHORT).show();

            // Повертаємось на попередній екран
            finish();
        });
    }
}
