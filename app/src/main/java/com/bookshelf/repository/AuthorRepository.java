package com.bookshelf.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.bookshelf.api.MockApiService;
import com.bookshelf.db.AppDatabase;
import com.bookshelf.db.AuthorDao;
import com.bookshelf.db.AuthorEntity;
import com.bookshelf.models.SyncStatus;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository для авторів — offline-first стратегія (Практична 2).
 *
 * Читання завжди з локальної бази (Room).
 * При refreshFromServer() — оновлення з API.
 */
public class AuthorRepository {

    private final AuthorDao authorDao;
    private final MockApiService apiService;
    private final ExecutorService executor;

    public AuthorRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.authorDao = db.authorDao();
        this.apiService = new MockApiService();
        this.executor = Executors.newFixedThreadPool(2);
    }

    /** Прочитати список усіх авторів (LiveData) */
    public LiveData<List<AuthorEntity>> getAllAuthors() {
        return authorDao.getAllAuthors();
    }

    /** Оновити локальну базу даними з сервера */
    public void refreshFromServer() {
        apiService.fetchAuthors(new MockApiService.ApiCallback<List<AuthorEntity>>() {
            @Override
            public void onSuccess(List<AuthorEntity> serverAuthors) {
                executor.execute(() -> {
                    for (AuthorEntity a : serverAuthors) {
                        a.setSyncStatus(SyncStatus.SYNCED.name());
                    }
                    authorDao.insertAll(serverAuthors);
                });
            }

            @Override
            public void onError(String errorMessage) {
                // API недоступний — працюємо з кешованими даними
            }
        });
    }
}
