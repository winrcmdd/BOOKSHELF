package com.bookshelf.biometric;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.concurrent.Executor;

/**
 * Менеджер біометричної автентифікації (Практична 4).
 *
 * Керує біометричним датчиком пристрою:
 * - Перевіряє наявність та доступність датчика
 * - Ініціює запит автентифікації з локалізованим описом
 * - Обробляє всі стани: Idle → Authenticating → Success / Failed / Unavailable
 * - Зберігає налаштування користувача в SharedPreferences
 *
 * Singleton — стан зберігається централізовано.
 */
public class BiometricManager {

    private static final String TAG = "BiometricManager";
    private static final String PREFS_NAME = "biometric_prefs";
    private static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";
    private static final String KEY_LOCK_TIMEOUT = "lock_timeout_seconds";

    private static BiometricManager instance;

    private final Context appContext;
    private final MutableLiveData<AuthState> authState = new MutableLiveData<>(AuthState.IDLE);
    private boolean useMock = false;
    private MockBiometricManager mockManager;

    private BiometricManager(Context context) {
        this.appContext = context.getApplicationContext();
    }

    /**
     * Отримати singleton-інстанс BiometricManager.
     */
    public static synchronized BiometricManager getInstance(Context context) {
        if (instance == null) {
            instance = new BiometricManager(context);
        }
        return instance;
    }

    /**
     * Для тестування — дозволяє скинути інстанс.
     */
    public static synchronized void resetInstance() {
        instance = null;
    }

    /**
     * Увімкнути режим заглушки (для емулятора без датчика).
     */
    public void setUseMock(boolean useMock) {
        this.useMock = useMock;
        if (useMock && mockManager == null) {
            mockManager = new MockBiometricManager();
        }
    }

    public boolean isUsingMock() {
        return useMock;
    }

    /**
     * checkAvailability() — перевіряє наявність та тип біометричного датчика.
     *
     * @return BiometricType — тип доступного датчика або NONE
     */
    public BiometricType checkAvailability() {
        if (useMock) {
            return mockManager.checkAvailability();
        }

        try {
            androidx.biometric.BiometricManager biometricManager =
                    androidx.biometric.BiometricManager.from(appContext);

            int canAuthenticate = biometricManager.canAuthenticate(
                    androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG);

            switch (canAuthenticate) {
                case androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS:
                    Log.d(TAG, "Біометрія доступна");
                    return detectBiometricType();

                case androidx.biometric.BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                    Log.d(TAG, "Немає біометричного обладнання");
                    return BiometricType.NONE;

                case androidx.biometric.BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                    Log.d(TAG, "Біометричне обладнання недоступне");
                    return BiometricType.NONE;

                case androidx.biometric.BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                    Log.d(TAG, "Біометрія не налаштована користувачем");
                    return BiometricType.NONE;

                default:
                    return BiometricType.NONE;
            }
        } catch (Exception e) {
            Log.e(TAG, "Помилка перевірки біометрії", e);
            return BiometricType.NONE;
        }
    }

    /**
     * authenticate(reason) — ініціює запит біометричної автентифікації.
     *
     * @param activity FragmentActivity для показу діалогу
     * @param reason   Текст, який бачить користувач (причина запиту)
     * @param callback Callback з результатом
     */
    public void authenticate(FragmentActivity activity, String reason, BiometricAuthCallback callback) {
        if (useMock) {
            authState.setValue(AuthState.AUTHENTICATING);
            mockManager.authenticate(reason, new BiometricAuthCallback() {
                @Override
                public void onSuccess() {
                    authState.postValue(AuthState.SUCCESS);
                    callback.onSuccess();
                }

                @Override
                public void onFailed(String errorMessage) {
                    authState.postValue(AuthState.FAILED);
                    callback.onFailed(errorMessage);
                }

                @Override
                public void onCancelled() {
                    authState.postValue(AuthState.FAILED);
                    callback.onCancelled();
                }
            });
            return;
        }

        // Перевірка доступності
        if (checkAvailability() == BiometricType.NONE) {
            authState.setValue(AuthState.UNAVAILABLE);
            callback.onFailed("Біометрія недоступна на цьому пристрої");
            return;
        }

        authState.setValue(AuthState.AUTHENTICATING);

        Executor executor = ContextCompat.getMainExecutor(activity);

        BiometricPrompt biometricPrompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        Log.d(TAG, "Автентифікація успішна");
                        authState.setValue(AuthState.SUCCESS);
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Log.d(TAG, "Автентифікація не вдалась");
                        // Не змінюємо стан — система дозволяє повторну спробу
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Log.d(TAG, "Помилка автентифікації: " + errString);

                        if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                                errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                            authState.setValue(AuthState.FAILED);
                            callback.onCancelled();
                        } else {
                            authState.setValue(AuthState.FAILED);
                            callback.onFailed(errString.toString());
                        }
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("BookShelf — Автентифікація")
                .setSubtitle(reason)
                .setNegativeButtonText("Скасувати")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    /**
     * isEnabledByUser() — чи увімкнено біометрію в налаштуваннях застосунку.
     */
    public boolean isEnabledByUser() {
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
    }

    /**
     * Зберегти налаштування біометрії (увімкнути/вимкнути).
     */
    public void setEnabledByUser(boolean enabled) {
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply();
    }

    /**
     * Отримати таймаут блокування (секунди у фоні перед блокуванням).
     */
    public int getLockTimeout() {
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_LOCK_TIMEOUT, 30); // за замовчуванням 30 секунд
    }

    /**
     * Зберегти таймаут блокування.
     */
    public void setLockTimeout(int seconds) {
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_LOCK_TIMEOUT, seconds).apply();
    }

    /**
     * Отримати LiveData зі станом автентифікації для UI.
     */
    public LiveData<AuthState> getAuthState() {
        return authState;
    }

    /**
     * Скинути стан до Idle.
     */
    public void resetState() {
        authState.setValue(AuthState.IDLE);
    }

    /**
     * Визначити тип біометричного датчика.
     */
    private BiometricType detectBiometricType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // На Android 10+ можна перевірити тип
            return BiometricType.FINGERPRINT; // Найпоширеніший тип
        }
        return BiometricType.FINGERPRINT;
    }

    private SharedPreferences getPrefs() {
        return appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
