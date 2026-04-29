package com.bookshelf;

import com.bookshelf.biometric.AuthState;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Тести для AuthState — стани біометричної автентифікації (Практична 4).
 */
public class AuthStateTest {

    @Test
    public void testAllStatesExist() {
        AuthState[] states = AuthState.values();
        assertEquals(5, states.length);
    }

    @Test
    public void testIdleState() {
        AuthState state = AuthState.IDLE;
        assertEquals("IDLE", state.name());
        assertEquals(0, state.ordinal());
    }

    @Test
    public void testAuthenticatingState() {
        AuthState state = AuthState.AUTHENTICATING;
        assertEquals("AUTHENTICATING", state.name());
    }

    @Test
    public void testSuccessState() {
        AuthState state = AuthState.SUCCESS;
        assertEquals("SUCCESS", state.name());
    }

    @Test
    public void testFailedState() {
        AuthState state = AuthState.FAILED;
        assertEquals("FAILED", state.name());
    }

    @Test
    public void testUnavailableState() {
        AuthState state = AuthState.UNAVAILABLE;
        assertEquals("UNAVAILABLE", state.name());
    }

    @Test
    public void testValueOf() {
        assertEquals(AuthState.IDLE, AuthState.valueOf("IDLE"));
        assertEquals(AuthState.SUCCESS, AuthState.valueOf("SUCCESS"));
        assertEquals(AuthState.FAILED, AuthState.valueOf("FAILED"));
    }

    @Test
    public void testStateTransitionOrder() {
        // Перевіряємо порядок: IDLE < AUTHENTICATING < SUCCESS
        assertTrue(AuthState.IDLE.ordinal() < AuthState.AUTHENTICATING.ordinal());
        assertTrue(AuthState.AUTHENTICATING.ordinal() < AuthState.SUCCESS.ordinal());
    }
}
