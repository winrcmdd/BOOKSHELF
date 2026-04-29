package com.bookshelf;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.biometric.AuthState;
import com.bookshelf.biometric.BiometricAuthCallback;
import com.bookshelf.biometric.BiometricManager;
import com.bookshelf.biometric.BiometricType;
import com.bookshelf.deeplink.NavigationManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Екран входу з біометрією (Практична 4).
 *
 * Повноцінний login-екран з кнопкою «Увійти через біометрію» поряд із формою логін/пароль.
 * При успішній автентифікації — перехід до MainActivity.
 * При відмові або помилці — коректне повідомлення без краша.
 *
 * Практична 5: Після авторизації перевіряє pending deep link.
 * Якщо є збережений deep link (наприклад, invite) — передає його в MainActivity
 * через Intent.setData(), щоб навігація продовжилась після входу.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnBiometric;
    private TextView tvAuthStatus;
    private ProgressBar progressBar;
    private BiometricManager biometricManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        biometricManager = BiometricManager.getInstance(this);
        // Увімкнути мок для емулятора без датчика
        biometricManager.setUseMock(true);

        initViews();
        setupListeners();
        observeAuthState();
        checkBiometricAvailability();

        // Практична 5: Якщо LoginActivity отримала deep link Intent —
        // зберігаємо його як pending, щоб обробити після авторизації
        if (getIntent() != null && getIntent().getData() != null) {
            String url = getIntent().getData().toString();
            Log.d(TAG, "Отримано deep link до авторизації, зберігаємо pending: " + url);
            NavigationManager.getInstance().setPendingDeepLink(url);
        }
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnBiometric = findViewById(R.id.btnBiometric);
        tvAuthStatus = findViewById(R.id.tvAuthStatus);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        // Вхід через логін/пароль
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заповніть всі поля", Toast.LENGTH_SHORT).show();
                return;
            }

            // Простий mock-логін (будь-які дані підходять)
            navigateToMain();
        });

        // Вхід через біометрію
        btnBiometric.setOnClickListener(v -> {
            biometricManager.authenticate(this, "Підтвердіть вашу особу для входу",
                    new BiometricAuthCallback() {
                        @Override
                        public void onSuccess() {
                            navigateToMain();
                        }

                        @Override
                        public void onFailed(String errorMessage) {
                            showStatus("Помилка: " + errorMessage, false);
                        }

                        @Override
                        public void onCancelled() {
                            showStatus("Автентифікацію скасовано", false);
                        }
                    });
        });
    }

    /**
     * Спостерігаємо за станом автентифікації через LiveData.
     */
    private void observeAuthState() {
        biometricManager.getAuthState().observe(this, state -> {
            switch (state) {
                case IDLE:
                    progressBar.setVisibility(View.GONE);
                    tvAuthStatus.setVisibility(View.GONE);
                    break;

                case AUTHENTICATING:
                    progressBar.setVisibility(View.VISIBLE);
                    tvAuthStatus.setVisibility(View.VISIBLE);
                    tvAuthStatus.setText("Очікування біометрії...");
                    tvAuthStatus.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    showStatus("✔ Автентифікація успішна!", true);
                    break;

                case FAILED:
                    progressBar.setVisibility(View.GONE);
                    break;

                case UNAVAILABLE:
                    progressBar.setVisibility(View.GONE);
                    showStatus("Біометрія недоступна", false);
                    btnBiometric.setEnabled(false);
                    break;
            }
        });
    }

    /**
     * Перевірити доступність біометрії та оновити кнопку.
     */
    private void checkBiometricAvailability() {
        BiometricType type = biometricManager.checkAvailability();

        if (type == BiometricType.NONE) {
            btnBiometric.setEnabled(false);
            btnBiometric.setText("Біометрія недоступна");
        } else {
            btnBiometric.setEnabled(true);
            switch (type) {
                case FINGERPRINT:
                    btnBiometric.setText("Увійти через відбиток пальця");
                    break;
                case FACE:
                    btnBiometric.setText("Увійти через Face ID");
                    break;
                default:
                    btnBiometric.setText("Увійти через біометрію");
                    break;
            }
        }
    }

    private void showStatus(String message, boolean isSuccess) {
        tvAuthStatus.setVisibility(View.VISIBLE);
        tvAuthStatus.setText(message);
        tvAuthStatus.setTextColor(isSuccess ?
                getResources().getColor(android.R.color.holo_green_dark) :
                getResources().getColor(android.R.color.holo_red_dark));
    }

    /**
     * Перехід до MainActivity після успішної авторизації.
     *
     * Практична 5: Перевіряє pending deep link.
     * Якщо є збережений deep link — передає його в MainActivity через Intent.setData(),
     * щоб deep link обробився після входу.
     */
    private void navigateToMain() {
        Toast.makeText(this, "Вхід успішний!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // Практична 5: Передаємо pending deep link в MainActivity
        NavigationManager navManager = NavigationManager.getInstance();
        if (navManager.hasPendingDeepLink()) {
            String pendingUrl = navManager.consumePendingDeepLink();
            Log.d(TAG, "Передаємо pending deep link в MainActivity: " + pendingUrl);
            intent.setData(Uri.parse(pendingUrl));
        }

        startActivity(intent);
        finish();
    }
}
