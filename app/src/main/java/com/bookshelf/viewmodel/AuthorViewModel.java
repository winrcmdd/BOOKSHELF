package com.bookshelf.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.bookshelf.db.AuthorEntity;
import com.bookshelf.repository.AuthorRepository;

import java.util.List;

/**
 * ViewModel для списку авторів (Практична 2).
 */
public class AuthorViewModel extends AndroidViewModel {

    private final AuthorRepository repository;
    private final LiveData<List<AuthorEntity>> allAuthors;

    public AuthorViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthorRepository(application);
        allAuthors = repository.getAllAuthors();
        repository.refreshFromServer();
    }

    /** LiveData зі списком усіх авторів */
    public LiveData<List<AuthorEntity>> getAllAuthors() {
        return allAuthors;
    }

    /** Оновити дані з сервера */
    public void refreshFromServer() {
        repository.refreshFromServer();
    }
}
