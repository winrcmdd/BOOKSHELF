package com.bookshelf;

import com.bookshelf.models.SyncStatus;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Тести для SyncStatus enum — перевірка всіх станів синхронізації.
 */
public class SyncStatusTest {

    @Test
    public void testSyncStatusValues() {
        SyncStatus[] values = SyncStatus.values();
        assertEquals("Має бути 3 стани синхронізації", 3, values.length);
    }

    @Test
    public void testSyncStatusSynced() {
        assertEquals("SYNCED", SyncStatus.SYNCED.name());
    }

    @Test
    public void testSyncStatusPending() {
        assertEquals("PENDING", SyncStatus.PENDING.name());
    }

    @Test
    public void testSyncStatusError() {
        assertEquals("ERROR", SyncStatus.ERROR.name());
    }

    @Test
    public void testSyncStatusValueOf() {
        assertEquals(SyncStatus.SYNCED, SyncStatus.valueOf("SYNCED"));
        assertEquals(SyncStatus.PENDING, SyncStatus.valueOf("PENDING"));
        assertEquals(SyncStatus.ERROR, SyncStatus.valueOf("ERROR"));
    }
}
