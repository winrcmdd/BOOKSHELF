package com.bookshelf.biometric;

/**
 * Callback для результату біометричної автентифікації (Практична 4).
 */
public interface BiometricAuthCallback {
    /** Автентифікація пройшла успішно */
    void onSuccess();

    /** Автентифікація не вдалась (невпізнання або помилка) */
    void onFailed(String errorMessage);

    /** Користувач скасував автентифікацію */
    void onCancelled();
}
