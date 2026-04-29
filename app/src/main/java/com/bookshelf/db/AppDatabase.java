package com.bookshelf.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Room Database — головна точка доступу до локальної SQLite бази даних.
 * Містить три таблиці: books, authors, reviews.
 *
 * Використовує патерн Singleton для єдиного екземпляра бази.
 */
@Database(entities = {BookEntity.class, AuthorEntity.class, ReviewEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    /** DAO для роботи з книгами */
    public abstract BookDao bookDao();

    /** DAO для роботи з авторами */
    public abstract AuthorDao authorDao();

    /** DAO для роботи з відгуками */
    public abstract ReviewDao reviewDao();

    /**
     * Отримати єдиний екземпляр бази даних (Singleton).
     * При першому виклику створює базу "bookshelf_db".
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "bookshelf_db"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
