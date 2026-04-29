package com.bookshelf;

import com.bookshelf.biometric.BiometricAuthCallback;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Тести для BiometricAuthCallback — перевірка контракту callback (Практична 4).
 */
public class BiometricAuthCallbackTest {

    @Test
    public void testSuccessCallback() {
        final boolean[] called = {false};
        BiometricAuthCallback callback = new BiometricAuthCallback() {
            @Override
            public void onSuccess() { called[0] = true; }
            @Override
            public void onFailed(String errorMessage) { fail("Should not be called"); }
            @Override
            public void onCancelled() { fail("Should not be called"); }
        };
        callback.onSuccess();
        assertTrue("onSuccess повинен бути викликаний", called[0]);
    }

    @Test
    public void testFailedCallback() {
        final String[] errorMsg = {null};
        BiometricAuthCallback callback = new BiometricAuthCallback() {
            @Override
            public void onSuccess() { fail("Should not be called"); }
            @Override
            public void onFailed(String errorMessage) { errorMsg[0] = errorMessage; }
            @Override
            public void onCancelled() { fail("Should not be called"); }
        };
        callback.onFailed("Відбиток не розпізнано");
        assertEquals("Відбиток не розпізнано", errorMsg[0]);
    }

    @Test
    public void testCancelledCallback() {
        final boolean[] cancelled = {false};
        BiometricAuthCallback callback = new BiometricAuthCallback() {
            @Override
            public void onSuccess() { fail("Should not be called"); }
            @Override
            public void onFailed(String errorMessage) { fail("Should not be called"); }
            @Override
            public void onCancelled() { cancelled[0] = true; }
        };
        callback.onCancelled();
        assertTrue("onCancelled повинен бути викликаний", cancelled[0]);
    }

    @Test
    public void testFailedCallbackWithNullMessage() {
        final String[] errorMsg = {"initial"};
        BiometricAuthCallback callback = new BiometricAuthCallback() {
            @Override
            public void onSuccess() {}
            @Override
            public void onFailed(String errorMessage) { errorMsg[0] = errorMessage; }
            @Override
            public void onCancelled() {}
        };
        callback.onFailed(null);
        assertNull(errorMsg[0]);
    }

    @Test
    public void testCallbackSequence() {
        // Перевіряємо що можна створити callback і викликати різні методи послідовно
        final int[] callCount = {0};
        BiometricAuthCallback callback = new BiometricAuthCallback() {
            @Override
            public void onSuccess() { callCount[0]++; }
            @Override
            public void onFailed(String errorMessage) { callCount[0]++; }
            @Override
            public void onCancelled() { callCount[0]++; }
        };
        callback.onSuccess();
        callback.onFailed("test");
        callback.onCancelled();
        assertEquals(3, callCount[0]);
    }
}
