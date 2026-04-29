package com.bookshelf;

import com.bookshelf.db.AuthorEntity;
import com.bookshelf.models.SyncStatus;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Тести для AuthorEntity — перевірка створення та полів.
 */
public class AuthorEntityTest {

    private AuthorEntity author;

    @Before
    public void setUp() {
        author = new AuthorEntity();
        author.setId(1);
        author.setName("Ліна Костенко");
        author.setCountry("Україна");
        author.setBirthYear(1930);
        author.setBooksCount(15);
        author.setBiography("Видатна українська поетеса");
        author.setAlive(true);
    }

    @Test
    public void testAuthorCreation() {
        assertNotNull(author);
        assertEquals(1, author.getId());
        assertEquals("Ліна Костенко", author.getName());
    }

    @Test
    public void testAuthorFields() {
        assertEquals("Україна", author.getCountry());
        assertEquals(1930, author.getBirthYear());
        assertEquals(15, author.getBooksCount());
        assertEquals("Видатна українська поетеса", author.getBiography());
        assertTrue(author.isAlive());
    }

    @Test
    public void testAuthorDefaultSyncStatus() {
        AuthorEntity newAuthor = new AuthorEntity();
        assertEquals(SyncStatus.SYNCED.name(), newAuthor.getSyncStatus());
    }

    @Test
    public void testAuthorSetAlive() {
        author.setAlive(false);
        assertFalse(author.isAlive());
    }
}
