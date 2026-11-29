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
 * VIEW – Màn hình Đăng Ký Tài Khoản Khách Hàng (RegisterActivity)
 * Đăng ký tài khoản trực tiếp lưu vào SQL Server (NhaTroDb) qua REST API.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etPhone, etEmail, etPassword;
    private Button btnRegister;
    private TextView tvLoginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName  = findViewById(R.id.etFullName);
        etPhone     = findViewById(R.id.etPhone);
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        btnRegister.setOnClickListener(v -> performRegister());
        tvLoginLink.setOnClickListener(v -> finish());
    }

    private void performRegister() {
        String fullName = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), "Vui lòng nhập đầy đủ thông tin bắt buộc!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        User newUser = new User(0, fullName, phone, email, password, "CUSTOMER", "", "");

        ApiClient.getApiService().register(newUser).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User registered = response.body();
                    SharedPrefManager.getInstance(RegisterActivity.this).saveUser(registered);

                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.putExtra("EXTRA_SUCCESS_MESSAGE", "🎉 Đăng ký tài khoản thành công cho " + fullName + "!");
                    startActivity(intent);
                    finishAffinity();
                } else {
                    Snackbar.make(findViewById(android.R.id.content), "❌ Đăng ký thất bại! Email hoặc SĐT đã tồn tại.", Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Snackbar.make(findViewById(android.R.id.content), "❌ Không thể kết nối đến máy chủ API!", Snackbar.LENGTH_LONG).show();
            }
        });
    }
}
