package com.bookshelf;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bookshelf.deeplink.NavigationManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/**
 * Практична 5: Deep Links — екран запрошення.
 *
 * Відкривається за посиланням bookshelf://invite/TOKEN.
 * Відображає опис запрошення та кнопки "Прийняти" / "Відхилити".
 *
 * Якщо користувач не авторизований — зберігає pending deep link
 * і перенаправляє на екран входу. Після авторизації повертається
 * до запрошення.
 */
public class InviteActivity extends AppCompatActivity {

    public static final String EXTRA_TOKEN = "invite_token";

    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invite);

        // Toolbar — кнопка "назад"
        MaterialToolbar toolbar = findViewById(R.id.toolbar_invite);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Отримуємо токен з Intent
        token = getIntent().getStringExtra(EXTRA_TOKEN);
        if (token == null || token.isEmpty()) {
            // Спробуємо отримати з URI
            if (getIntent().getData() != null) {
                String path = getIntent().getData().getPath();
                if (path != null && path.length() > 1) {
                    token = path.substring(1); // видаляємо "/"
                }
            }
        }

        // Відображаємо токен
        TextView tvToken = findViewById(R.id.tv_invite_token);
        TextView tvDescription = findViewById(R.id.tv_invite_description);
        TextView tvStatus = findViewById(R.id.tv_invite_status);
        LinearLayout buttonsLayout = findViewById(R.id.layout_invite_buttons);
        MaterialButton btnAccept = findViewById(R.id.btn_accept_invite);
        MaterialButton btnDecline = findViewById(R.id.btn_decline_invite);

        if (token != null && !token.isEmpty()) {
            tvToken.setText(token);
            tvDescription.setText(getString(R.string.invite_description));
        } else {
            tvToken.setText("—");
            tvDescription.setText(getString(R.string.invite_invalid));
            buttonsLayout.setVisibility(View.GONE);
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText(getString(R.string.invite_invalid));
            return;
        }

        // Кнопка "Прийняти"
        btnAccept.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.invite_accepted), Toast.LENGTH_SHORT).show();
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText(getString(R.string.invite_accepted));
            tvStatus.setTextColor(getResources().getColor(R.color.green));
            buttonsLayout.setVisibility(View.GONE);

            // Переходимо на головний екран
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Кнопка "Відхилити"
        btnDecline.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.invite_declined), Toast.LENGTH_SHORT).show();
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText(getString(R.string.invite_declined));
            tvStatus.setTextColor(getResources().getColor(R.color.red));
            buttonsLayout.setVisibility(View.GONE);
        });
    }
}
