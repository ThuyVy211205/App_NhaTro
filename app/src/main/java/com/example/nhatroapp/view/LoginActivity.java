package com.example.nhatroapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * VIEW – Màn hình Đăng Nhập (LoginActivity)
 * Xác thực qua ASP.NET Core 8 Web API & SQL Server.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail        = findViewById(R.id.etEmail);
        etPassword     = findViewById(R.id.etPassword);
        btnLogin       = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        checkAndShowSuccessMessage();

        btnLogin.setOnClickListener(v -> performLogin());

        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void checkAndShowSuccessMessage() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("EXTRA_SUCCESS_MESSAGE")) {
            String message = intent.getStringExtra("EXTRA_SUCCESS_MESSAGE");
            if (message != null && !message.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show();
                intent.removeExtra("EXTRA_SUCCESS_MESSAGE");
            }
        }
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), "Vui lòng nhập đầy đủ Email và Mật khẩu!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        User loginRequest = new User();
        loginRequest.setEmail(email);
        loginRequest.setPassword(password);

        ApiClient.getApiService().login(loginRequest).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User loggedInUser = response.body();
                    SharedPrefManager.getInstance(LoginActivity.this).saveUser(loggedInUser);

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("EXTRA_SUCCESS_MESSAGE", "🎉 Chào mừng " + loggedInUser.getFullName() + "! Đăng nhập thành công.");
                    startActivity(intent);
                    finish();
                } else {
                    Snackbar.make(findViewById(android.R.id.content), "❌ Email hoặc mật khẩu không đúng!", Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                String errorMsg = t.getMessage() != null ? t.getMessage() : t.toString();
                String currentUrl = ApiClient.getBaseUrl();

                Snackbar snackbar = Snackbar.make(
                        findViewById(android.R.id.content),
                        "❌ Lỗi kết nối API (" + currentUrl + "): " + errorMsg,
                        Snackbar.LENGTH_INDEFINITE
                );

                snackbar.setAction("THỬ LẠI", v -> performLogin());
                snackbar.show();
            }
        });
    }
}
