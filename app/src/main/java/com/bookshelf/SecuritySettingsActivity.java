package com.bookshelf;

import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.biometric.AuthState;
import com.bookshelf.biometric.BiometricAuthCallback;
import com.bookshelf.biometric.BiometricManager;
import com.bookshelf.biometric.BiometricType;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * Екран налаштувань безпеки (Практична 4).
 *
 * Дозволяє користувачу:
 * - Увімкнути / вимкнути біометричну автентифікацію тумблером
 * - Побачити тип підтримуваного датчика (Fingerprint, Face ID, відсутній)
 * - Налаштувати таймаут автоблокування
 * - Тестувати біометрію
 *
 * Налаштування зберігаються в SharedPreferences.
 */
public class SecuritySettingsActivity extends AppCompatActivity {

    private SwitchMaterial switchBiometric;
    private TextView tvSensorType, tvTimeoutValue, tvSecurityStatus;
    private SeekBar seekBarTimeout;
    private MaterialButton btnTestBiometric;
    private BiometricManager biometricManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_security_settings);
        }

        biometricManager = BiometricManager.getInstance(this);
        biometricManager.setUseMock(true);

        initViews();
        loadSettings();
        setupListeners();
        updateSecurityStatus();
    }

    private void initViews() {
        switchBiometric = findViewById(R.id.switchBiometric);
        tvSensorType = findViewById(R.id.tvSensorType);
        tvTimeoutValue = findViewById(R.id.tvTimeoutValue);
        tvSecurityStatus = findViewById(R.id.tvSecurityStatus);
        seekBarTimeout = findViewById(R.id.seekBarTimeout);
        btnTestBiometric = findViewById(R.id.btnTestBiometric);
    }

    private void loadSettings() {
        // Завантажити збережені налаштування
        switchBiometric.setChecked(biometricManager.isEnabledByUser());

        // Тип датчика
        BiometricType type = biometricManager.checkAvailability();
        switch (type) {
            case FINGERPRINT:
                tvSensorType.setText("Відбиток пальця (Fingerprint)");
                break;
            case FACE:
                tvSensorType.setText("Розпізнавання обличчя (Face ID)");
                break;
            case IRIS:
                tvSensorType.setText("Сканер райдужної оболонки");
                break;
            case MULTIPLE:
                tvSensorType.setText("Декілька типів");
                break;
            case NONE:
                tvSensorType.setText("Відсутній");
                switchBiometric.setEnabled(false);
                break;
        }

        // Таймаут
        int timeout = biometricManager.getLockTimeout();
        seekBarTimeout.setProgress(timeout);
        tvTimeoutValue.setText(timeout + " секунд");
    }

    private void setupListeners() {
        // Тумблер біометрії
        switchBiometric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            biometricManager.setEnabledByUser(isChecked);
            updateSecurityStatus();
            Toast.makeText(this,
                    isChecked ? "Біометрію увімкнено" : "Біометрію вимкнено",
                    Toast.LENGTH_SHORT).show();
        });

        // Повзунок таймауту
        seekBarTimeout.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int timeout = Math.max(5, progress); // Мінімум 5 секунд
                tvTimeoutValue.setText(timeout + " секунд");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int timeout = Math.max(5, seekBar.getProgress());
                biometricManager.setLockTimeout(timeout);
                updateSecurityStatus();
                Toast.makeText(SecuritySettingsActivity.this,
                        "Таймаут збережено: " + timeout + " сек", Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка тестування
        btnTestBiometric.setOnClickListener(v -> {
            biometricManager.authenticate(this, "Тестування біометрії",
                    new BiometricAuthCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(SecuritySettingsActivity.this,
                                    "✔ Тест пройдено успішно!", Toast.LENGTH_LONG).show();
                            updateSecurityStatus();
                        }

                        @Override
                        public void onFailed(String errorMessage) {
                            Toast.makeText(SecuritySettingsActivity.this,
                                    "✘ Тест не пройдено: " + errorMessage, Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onCancelled() {
                            Toast.makeText(SecuritySettingsActivity.this,
                                    "Тест скасовано", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    /**
     * Оновити інформацію про поточний стан безпеки.
     */
    private void updateSecurityStatus() {
        BiometricType type = biometricManager.checkAvailability();
        boolean enabled = biometricManager.isEnabledByUser();
        int timeout = biometricManager.getLockTimeout();

        StringBuilder status = new StringBuilder();
        status.append("• Біометрія: ").append(enabled ? "увімкнена ✔" : "вимкнена ✘").append("\n");
        status.append("• Тип датчика: ").append(getBiometricTypeName(type)).append("\n");
        status.append("• Автоблокування: через ").append(timeout).append(" сек у фоні\n");
        status.append("• Підтвердження видалення: ").append(enabled ? "біометрією" : "діалогом").append("\n");
        status.append("• Режим: ").append(biometricManager.isUsingMock() ? "заглушка (Mock)" : "реальний датчик");

        tvSecurityStatus.setText(status.toString());
    }

    private String getBiometricTypeName(BiometricType type) {
        switch (type) {
            case FINGERPRINT: return "Fingerprint";
            case FACE: return "Face ID";
            case IRIS: return "Iris";
            case MULTIPLE: return "Декілька";
            default: return "Відсутній";
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
