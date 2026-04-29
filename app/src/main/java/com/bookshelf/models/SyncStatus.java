package com.bookshelf.models;

/**
 * Статус синхронізації запису з сервером (Практична 2 — offline-first).
 *
 * SYNCED  — запис успішно синхронізований з сервером
 * PENDING — запис створений/змінений локально, очікує відправки на сервер
 * ERROR   — помилка при спробі синхронізації
 */
public enum SyncStatus {
    SYNCED,
    PENDING,
    ERROR
}
