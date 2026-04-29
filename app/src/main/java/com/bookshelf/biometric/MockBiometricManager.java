package com.bookshelf.biometric;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Заглушка BiometricManager для емуляторів без біометричного датчика (Практична 4).
 *
 * Імітує біометричну автентифікацію із затримкою 1.5 секунди.
 * Дозволяє задати заздалегідь визначений результат для тестування UI.
 *
 * Режими:
 * - SUCCESS — завжди повертає успішну автентифікацію
 * - FAIL — завжди повертає невдалу автентифікацію
 * - CANCEL — імітує скасування користувачем
 * - UNAVAILABLE — датчик недоступний
 */
public class MockBiometricManager {

    private static final String TAG = "MockBiometricManager";
    private static final long MOCK_DELAY_MS = 1500; // Імітація затримки датчика

    /** Режим роботи заглушки */
    public enum MockMode {
        SUCCESS,
        FAIL,
        CANCEL,
        UNAVAILABLE
    }

    private MockMode currentMode = MockMode.SUCCESS;
    private BiometricType mockBiometricType = BiometricType.FINGERPRINT;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public MockBiometricManager() {
        Log.d(TAG, "MockBiometricManager створено (режим: " + currentMode + ")");
    }

    /**
     * Встановити режим роботи заглушки.
     */
    public void setMockMode(MockMode mode) {
        this.currentMode = mode;
        Log.d(TAG, "Режим змінено на: " + mode);
    }

    public MockMode getMockMode() {
        return currentMode;
    }

    /**
     * Встановити тип біометрії, який повертає заглушка.
     */
    public void setMockBiometricType(BiometricType type) {
        this.mockBiometricType = type;
    }

    /**
     * Перевірка доступності — повертає заданий тип або NONE.
     */
    public BiometricType checkAvailability() {
        if (currentMode == MockMode.UNAVAILABLE) {
            return BiometricType.NONE;
        }
        return mockBiometricType;
    }

    /**
     * Імітація автентифікації із затримкою.
     *
     * @param reason   Причина запиту (для логування)
     * @param callback Callback з результатом
     */
    public void authenticate(String reason, BiometricAuthCallback callback) {
        Log.d(TAG, "Імітація автентифікації: " + reason + " (режим: " + currentMode + ")");

        handler.postDelayed(() -> {
            switch (currentMode) {
                case SUCCESS:
                    Log.d(TAG, "Mock: автентифікація успішна");
                    callback.onSuccess();
                    break;

                case FAIL:
                    Log.d(TAG, "Mock: автентифікація невдала");
                    callback.onFailed("Mock: відбиток не розпізнано");
                    break;

                case CANCEL:
                    Log.d(TAG, "Mock: автентифікація скасована");
                    callback.onCancelled();
                    break;

                case UNAVAILABLE:
                    Log.d(TAG, "Mock: датчик недоступний");
                    callback.onFailed("Mock: біометричний датчик недоступний");
                    break;
            }
        }, MOCK_DELAY_MS);
    }
}
