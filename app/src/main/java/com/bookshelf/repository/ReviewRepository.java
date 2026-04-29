package com.bookshelf.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.bookshelf.api.MockApiService;
import com.bookshelf.db.AppDatabase;
import com.bookshelf.db.ReviewDao;
import com.bookshelf.db.ReviewEntity;
import com.bookshelf.models.SyncStatus;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository для відгуків — offline-first стратегія (Практична 2).
 *
 * Читання завжди з локальної бази (Room).
 * При refreshFromServer() — оновлення з API.
 */
public class ReviewRepository {

    private final ReviewDao reviewDao;
    private final MockApiService apiService;
    private final ExecutorService executor;

    public ReviewRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.reviewDao = db.reviewDao();
        this.apiService = new MockApiService();
        this.executor = Executors.newFixedThreadPool(2);
    }

    /** Прочитати відгуки для книги (LiveData) */
    public LiveData<List<ReviewEntity>> getReviewsForBook(int bookId) {
        return reviewDao.getReviewsForBook(bookId);
    }

    /** Оновити відгуки для книги з сервера */
    public void refreshReviewsForBook(int bookId) {
        apiService.fetchReviewsForBook(bookId, new MockApiService.ApiCallback<List<ReviewEntity>>() {
            @Override
            public void onSuccess(List<ReviewEntity> serverReviews) {
                executor.execute(() -> {
                    for (ReviewEntity r : serverReviews) {
                        r.setSyncStatus(SyncStatus.SYNCED.name());
                    }
                    reviewDao.insertAll(serverReviews);
                });
            }

            @Override
            public void onError(String errorMessage) {
                // API недоступний — працюємо з кешованими даними
            }
        });
    }
}
