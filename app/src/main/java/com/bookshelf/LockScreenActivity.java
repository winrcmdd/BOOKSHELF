package com.bookshelf;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.biometric.AuthState;
import com.bookshelf.biometric.BiometricAuthCallback;
import com.bookshelf.biometric.BiometricManager;
import com.google.android.material.button.MaterialButton;

/**
 * Екран блокування застосунку (Практична 4).
 *
 * Автоматично з'являється після N секунд у фоні (N задається у налаштуваннях).
 * Запитує біометричну автентифікацію для розблокування.
 * При успіху — повертає до попереднього екрану.
 * При невдачі — залишається на екрані блокування.
 */
public class LockScreenActivity extends AppCompatActivity {

    private MaterialButton btnUnlock;
    private TextView tvAuthStatus;
    private ProgressBar progressBar;
    private BiometricManager biometricManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock_screen);

        // Заборонити кнопку "Назад" на екрані блокування
        // (користувач повинен пройти автентифікацію)

        biometricManager = BiometricManager.getInstance(this);
        biometricManager.setUseMock(true);

        initViews();
        setupListeners();
        observeAuthState();

        // Автоматично запустити автентифікацію при відкритті
        performAuthentication();
    }

    private void initViews() {
        btnUnlock = findViewById(R.id.btnUnlock);
        tvAuthStatus = findViewById(R.id.tvAuthStatus);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        btnUnlock.setOnClickListener(v -> performAuthentication());
    }

    private void observeAuthState() {
        biometricManager.getAuthState().observe(this, state -> {
            switch (state) {
                case IDLE:
                    progressBar.setVisibility(View.GONE);
                    tvAuthStatus.setVisibility(View.GONE);
                    btnUnlock.setEnabled(true);
                    break;

                case AUTHENTICATING:
                    progressBar.setVisibility(View.VISIBLE);
                    tvAuthStatus.setVisibility(View.VISIBLE);
                    tvAuthStatus.setText("Прикладіть палець до датчика...");
                    tvAuthStatus.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    btnUnlock.setEnabled(false);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    tvAuthStatus.setVisibility(View.VISIBLE);
                    tvAuthStatus.setText("✔ Розблоковано!");
                    tvAuthStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    break;

                case FAILED:
                    progressBar.setVisibility(View.GONE);
                    btnUnlock.setEnabled(true);
                    break;

                case UNAVAILABLE:
                    progressBar.setVisibility(View.GONE);
                    tvAuthStatus.setVisibility(View.VISIBLE);
                    tvAuthStatus.setText("Біометрія недоступна. Використайте пароль.");
                    tvAuthStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    btnUnlock.setEnabled(false);
                    // Якщо біометрія недоступна — пропускаємо блокування
                    finish();
                    break;
            }
        });
    }

    private void performAuthentication() {
        biometricManager.authenticate(this, "Розблокуйте BookShelf",
                new BiometricAuthCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(LockScreenActivity.this,
                                "Розблоковано!", Toast.LENGTH_SHORT).show();
                        biometricManager.resetState();
                        finish(); // Повернення до попереднього екрану
                    }

                    @Override
                    public void onFailed(String errorMessage) {
                        tvAuthStatus.setVisibility(View.VISIBLE);
                        tvAuthStatus.setText("Спробуйте ще раз");
                        tvAuthStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }

                    @Override
                    public void onCancelled() {
                        tvAuthStatus.setVisibility(View.VISIBLE);
                        tvAuthStatus.setText("Натисніть кнопку для повторної спроби");
                        tvAuthStatus.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    }
                });
    }

    /**
     * Заборонити кнопку "Назад" — користувач повинен автентифікуватись.
     */
    @Override
    public void onBackPressed() {
        // Не дозволяємо вийти без автентифікації
        Toast.makeText(this, "Пройдіть автентифікацію для розблокування", Toast.LENGTH_SHORT).show();
    }
}
