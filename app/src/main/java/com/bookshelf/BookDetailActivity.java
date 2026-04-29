package com.bookshelf;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookshelf.adapters.ReviewAdapter;
import com.bookshelf.db.BookEntity;
import com.bookshelf.db.EntityMapper;
import com.bookshelf.models.Book;
import com.bookshelf.models.Review;
import com.bookshelf.models.SyncStatus;
import com.bookshelf.repository.ReviewRepository;
import com.bookshelf.viewmodel.BookViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.bookshelf.biometric.BiometricManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Активність "Деталі книги" — показує повну інформацію про одну книгу.
 *
 * Практична 2: дані беруться з локального сховища (Room) через ViewModel.
 * LiveData забезпечує реактивне оновлення UI.
 * Також відображає syncStatus та кнопку видалення.
 */
public class BookDetailActivity extends AppCompatActivity {

    private BookViewModel bookViewModel;
    private ReviewRepository reviewRepository;
    private int bookId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        // Налаштування кнопки "назад" у toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar_detail);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Отримуємо ID книги з Intent
        bookId = getIntent().getIntExtra("book_id", -1);

        // Ініціалізуємо ViewModel та ReviewRepository
        bookViewModel = new ViewModelProvider(this).get(BookViewModel.class);
        reviewRepository = new ReviewRepository(getApplication());

        // Підписуємось на LiveData — дані книги з локального сховища (Room)
        bookViewModel.getBookById(bookId).observe(this, bookEntity -> {
            if (bookEntity != null) {
                displayBookDetails(bookEntity);
            }
        });

        // Підписуємось на відгуки з Room
        RecyclerView recyclerReviews = findViewById(R.id.recycler_reviews);
        recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
        ReviewAdapter reviewAdapter = new ReviewAdapter(new ArrayList<>());
        recyclerReviews.setAdapter(reviewAdapter);

        reviewRepository.getReviewsForBook(bookId).observe(this, reviewEntities -> {
            List<Review> reviews = EntityMapper.toReviewList(reviewEntities);
            reviewAdapter.updateList(reviews);
        });

        // Оновлюємо відгуки з сервера (offline-first)
        reviewRepository.refreshReviewsForBook(bookId);

        // Кнопка "Видалити книгу" — видаляє з Room та закриває екран
        MaterialButton btnDelete = findViewById(R.id.btn_delete_book);
        btnDelete.setOnClickListener(v -> showDeleteDialog());
    }

    /**
     * Показати діалог підтвердження видалення.
     */
    /**
     * Launcher для отримання результату біометричного підтвердження.
     */
    private final ActivityResultLauncher<Intent> confirmDeleteLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Біометрія підтверджена — видаляємо книгу
                    bookViewModel.deleteBook(bookId);
                    Toast.makeText(this, "Книгу видалено", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Видалення скасовано", Toast.LENGTH_SHORT).show();
                }
            });

    private void showDeleteDialog() {
        BiometricManager biometricManager = BiometricManager.getInstance(this);
        if (biometricManager.isEnabledByUser()) {
            // Біометрія увімкнена — переходимо на екран підтвердження
            Intent intent = new Intent(this, ConfirmActionActivity.class);
            intent.putExtra("action_description", "Видалення книги");
            confirmDeleteLauncher.launch(intent);
        } else {
            // Біометрія вимкнена — звичайний діалог
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_message)
                    .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                        bookViewModel.deleteBook(bookId);
                        Toast.makeText(this, "Книгу видалено", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton(R.string.dialog_no, null)
                    .show();
        }
    }

    /**
     * Заповнити UI даними з BookEntity (локальне сховище).
     */
    private void displayBookDetails(BookEntity bookEntity) {
        Book book = EntityMapper.toBook(bookEntity);

        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvAuthor = findViewById(R.id.tv_detail_author);
        TextView tvRating = findViewById(R.id.tv_detail_rating);
        TextView tvRatingNumber = findViewById(R.id.tv_detail_rating_number);
        TextView tvPages = findViewById(R.id.tv_detail_pages);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvStatus = findViewById(R.id.tv_detail_status);
        TextView tvSyncStatus = findViewById(R.id.tv_detail_sync_status);
        TextView tvDescription = findViewById(R.id.tv_detail_description);

        tvTitle.setText(book.getTitle());
        tvAuthor.setText(book.getAuthor());
        tvRating.setText(book.getRatingStars());
        tvRatingNumber.setText(String.format("(%.1f / 5.0)", book.getRating()));
        tvPages.setText(String.valueOf(book.getPageCount()));
        tvDate.setText(book.getFormattedDate());
        tvDescription.setText(book.getDescription());

        // Статус прочитання
        if (book.isRead()) {
            tvStatus.setText("Прочитано");
            tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
        } else {
            tvStatus.setText("Не прочитано");
            tvStatus.setTextColor(Color.parseColor("#F44336"));
            tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
        }

        // Відображення syncStatus (Практична 2 — offline-first)
        displaySyncStatus(tvSyncStatus, bookEntity.getSyncStatus());
    }

    /**
     * Відображає статус синхронізації запису з сервером.
     * SYNCED — зелений, PENDING — жовтий, ERROR — червоний.
     */
    private void displaySyncStatus(TextView tvSync, String status) {
        if (status == null) status = SyncStatus.SYNCED.name();

        switch (status) {
            case "SYNCED":
                tvSync.setText(R.string.sync_synced);
                tvSync.setTextColor(Color.parseColor("#4CAF50"));
                tvSync.setBackgroundColor(Color.parseColor("#E8F5E9"));
                break;
            case "PENDING":
                tvSync.setText(R.string.sync_pending);
                tvSync.setTextColor(Color.parseColor("#FF6F00"));
                tvSync.setBackgroundColor(Color.parseColor("#FFF3E0"));
                break;
            case "ERROR":
                tvSync.setText(R.string.sync_error);
                tvSync.setTextColor(Color.parseColor("#F44336"));
                tvSync.setBackgroundColor(Color.parseColor("#FFEBEE"));
                break;
            default:
                tvSync.setText(status);
                tvSync.setTextColor(Color.parseColor("#757575"));
                break;
        }
    }
}
