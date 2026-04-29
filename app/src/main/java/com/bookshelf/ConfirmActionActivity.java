package com.bookshelf;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.biometric.BiometricAuthCallback;
import com.bookshelf.biometric.BiometricManager;
import com.google.android.material.button.MaterialButton;

/**
 * Екран підтвердження критичної дії через біометрію (Практична 4).
 *
 * Небезпечна операція (видалення всіх книг, очищення бази, видалення акаунту)
 * вимагає підтвердження через біометрію замість простого діалогового вікна.
 *
 * Використання:
 * Intent intent = new Intent(this, ConfirmActionActivity.class);
 * intent.putExtra("action_name", "Видалити всі книги");
 * intent.putExtra("action_code", ACTION_DELETE_ALL);
 * startActivityForResult(intent, REQUEST_CONFIRM);
 *
 * Результат: RESULT_OK якщо підтверджено, RESULT_CANCELED якщо скасовано.
 */
public class ConfirmActionActivity extends AppCompatActivity {

    public static final String EXTRA_ACTION_NAME = "action_name";
    public static final String EXTRA_ACTION_CODE = "action_code";
    public static final int ACTION_DELETE_ALL_BOOKS = 1;
    public static final int ACTION_CLEAR_DATABASE = 2;
    public static final int ACTION_DELETE_ACCOUNT = 3;

    private TextView tvActionName, tvStatus;
    private MaterialButton btnConfirmBiometric, btnCancel;
    private ProgressBar progressBar;
    private BiometricManager biometricManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_action);

        biometricManager = BiometricManager.getInstance(this);
        biometricManager.setUseMock(true);

        initViews();
        loadIntentData();
        setupListeners();
    }

    private void initViews() {
        tvActionName = findViewById(R.id.tvActionName);
        tvStatus = findViewById(R.id.tvStatus);
        btnConfirmBiometric = findViewById(R.id.btnConfirmBiometric);
        btnCancel = findViewById(R.id.btnCancel);
        progressBar = findViewById(R.id.progressBar);
    }

    private void loadIntentData() {
        Intent intent = getIntent();
        String actionName = intent.getStringExtra(EXTRA_ACTION_NAME);
        if (actionName != null && !actionName.isEmpty()) {
            tvActionName.setText(actionName);
        } else {
            tvActionName.setText("Критична дія");
        }
    }

    private void setupListeners() {
        btnConfirmBiometric.setOnClickListener(v -> performBiometricConfirmation());

        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void performBiometricConfirmation() {
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
        btnConfirmBiometric.setEnabled(false);

        biometricManager.authenticate(this,
                "Підтвердіть критичну дію біометрією",
                new BiometricAuthCallback() {
                    @Override
                    public void onSuccess() {
                        progressBar.setVisibility(View.GONE);
                        tvStatus.setVisibility(View.VISIBLE);
                        tvStatus.setText("✔ Підтверджено!");
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                        Toast.makeText(ConfirmActionActivity.this,
                                "Дію підтверджено біометрією", Toast.LENGTH_SHORT).show();

                        // Повернути результат — дія підтверджена
                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void onFailed(String errorMessage) {
                        progressBar.setVisibility(View.GONE);
                        tvStatus.setVisibility(View.VISIBLE);
                        tvStatus.setText("✘ " + errorMessage);
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        btnConfirmBiometric.setEnabled(true);
                    }

                    @Override
                    public void onCancelled() {
                        progressBar.setVisibility(View.GONE);
                        tvStatus.setVisibility(View.VISIBLE);
                        tvStatus.setText("Скасовано. Спробуйте ще раз.");
                        tvStatus.setTextColor(getResources().getColor(android.R.color.darker_gray));
                        btnConfirmBiometric.setEnabled(true);
                    }
                });
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_CANCELED);
        super.onBackPressed();
    }
}
