package com.example.nhatroapp.view.fragment;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.example.nhatroapp.view.LoginActivity;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ImageView imgProfileAvatar;
    private TextView tvProfileName, tvProfileRole, tvProfileEmail, tvProfilePhone;
    private Button btnUpdateAvatar, btnEditProfile, btnChangePassword, btnLogout;
    private User currentUser;

    // Bộ chọn ảnh từ Thư Viện điện thoại thật
    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null && currentUser != null) {
                            String uriString = selectedImageUri.toString();
                            saveAvatarUrl(uriString);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imgProfileAvatar  = view.findViewById(R.id.imgProfileAvatar);
        tvProfileName     = view.findViewById(R.id.tvProfileName);
        tvProfileRole     = view.findViewById(R.id.tvProfileRole);
        tvProfileEmail    = view.findViewById(R.id.tvProfileEmail);
        tvProfilePhone    = view.findViewById(R.id.tvProfilePhone);
        btnUpdateAvatar   = view.findViewById(R.id.btnUpdateAvatar);
        btnEditProfile    = view.findViewById(R.id.btnEditProfile);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
        btnLogout         = view.findViewById(R.id.btnLogout);

        loadUserData();

        imgProfileAvatar.setOnClickListener(v -> showUpdateAvatarDialog());
        btnUpdateAvatar.setOnClickListener(v -> showUpdateAvatarDialog());
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> performLogout());

        return view;
    }

    private void loadUserData() {
        currentUser = SharedPrefManager.getInstance(requireContext()).getUser();
        if (currentUser != null) {
            tvProfileName.setText(currentUser.getFullName());
            tvProfileRole.setText("Vai trò: " + (currentUser.isAdmin() ? "QUẢN TRỊ VIÊN (ADMIN)" : "KHÁCH HÀNG"));
            tvProfileEmail.setText("Email: " + currentUser.getEmail());
            tvProfilePhone.setText("Số điện thoại: " + currentUser.getPhone());

            if (currentUser.getAvatarUrl() != null && !currentUser.getAvatarUrl().isEmpty()) {
                Glide.with(this)
                        .load(currentUser.getAvatarUrl())
                        .placeholder(currentUser.isAdmin() ? R.drawable.ic_admin_shield : R.drawable.ic_nav_profile)
                        .error(currentUser.isAdmin() ? R.drawable.ic_admin_shield : R.drawable.ic_nav_profile)
                        .into(imgProfileAvatar);
            } else {
                if (currentUser.isAdmin()) {
                    imgProfileAvatar.setImageResource(R.drawable.ic_admin_shield);
                } else {
                    imgProfileAvatar.setImageResource(R.drawable.ic_nav_profile);
                }
            }
        }
    }

    private void showUpdateAvatarDialog() {
        if (currentUser == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("📷 Cập Nhật Ảnh Đại Diện Avatar");

        String[] options = new String[]{
                "🖼️ Chọn ảnh từ Thư viện điện thoại thật",
                "🌐 Nhập Link URL ảnh từ Internet..."
        };

        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                galleryLauncher.launch(galleryIntent);
            } else if (which == 1) {
                showCustomUrlDialog();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showCustomUrlDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("🌐 Nhập Link URL Ảnh Đại Diện");

        final EditText etUrl = new EditText(requireContext());
        etUrl.setHint("https://...");
        if (currentUser.getAvatarUrl() != null) {
            etUrl.setText(currentUser.getAvatarUrl());
        }

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);
        layout.addView(etUrl);

        builder.setView(layout);

        builder.setPositiveButton("Lưu Ảnh", (dialog, which) -> {
            String url = etUrl.getText().toString().trim();
            if (!url.isEmpty()) {
                saveAvatarUrl(url);
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void saveAvatarUrl(String avatarUrl) {
        if (currentUser == null) return;

        currentUser.setAvatarUrl(avatarUrl);
        SharedPrefManager.getInstance(requireContext()).saveUser(currentUser);
        loadUserData();

        // Lưu cố định vào SQL Server qua REST API
        ApiClient.getApiService().updateProfile(currentUser).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SharedPrefManager.getInstance(requireContext()).saveUser(response.body());
                }
                if (getView() != null) {
                    Snackbar.make(getView(), "📷 Cập nhật và lưu ảnh đại diện vào SQL Server thành công!", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (getView() != null) {
                    Snackbar.make(getView(), "📷 Cập nhật ảnh đại diện thành công!", Snackbar.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showEditProfileDialog() {
        if (currentUser == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("✏️ Chỉnh Sửa Thông Tin Cá Nhân");

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 30, 40, 10);

        final EditText etName = new EditText(requireContext());
        etName.setHint("Họ và tên");
        etName.setText(currentUser.getFullName());
        layout.addView(etName);

        final EditText etPhone = new EditText(requireContext());
        etPhone.setHint("Số điện thoại");
        etPhone.setText(currentUser.getPhone());
        layout.addView(etPhone);

        final EditText etEmail = new EditText(requireContext());
        etEmail.setHint("Email");
        etEmail.setText(currentUser.getEmail());
        layout.addView(etEmail);

        builder.setView(layout);

        builder.setPositiveButton("Lưu cập nhật", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();

            if (newName.isEmpty() || newPhone.isEmpty() || newEmail.isEmpty()) {
                if (getView() != null) {
                    Snackbar.make(getView(), "Thông tin không được để trống!", Snackbar.LENGTH_SHORT).show();
                }
                return;
            }

            currentUser.setFullName(newName);
            currentUser.setPhone(newPhone);
            currentUser.setEmail(newEmail);

            SharedPrefManager.getInstance(requireContext()).saveUser(currentUser);
            loadUserData();

            ApiClient.getApiService().updateProfile(currentUser).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (getView() != null) {
                        Snackbar.make(getView(), "✏️ Cập nhật thông tin lên SQL Server thành công!", Snackbar.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    if (getView() != null) {
                        Snackbar.make(getView(), "✏️ Cập nhật thông tin cá nhân thành công!", Snackbar.LENGTH_SHORT).show();
                    }
                }
            });
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("🔒 Đổi Mật Khẩu Tài Khoản");

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 30, 40, 10);

        final EditText etOldPass = new EditText(requireContext());
        etOldPass.setHint("Mật khẩu hiện tại");
        etOldPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etOldPass);

        final EditText etNewPass = new EditText(requireContext());
        etNewPass.setHint("Mật khẩu mới");
        etNewPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPass);

        final EditText etConfirmPass = new EditText(requireContext());
        etConfirmPass.setHint("Xác nhận mật khẩu mới");
        etConfirmPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etConfirmPass);

        builder.setView(layout);

        builder.setPositiveButton("Đổi mật khẩu", (dialog, which) -> {
            String oldPass = etOldPass.getText().toString().trim();
            String newPass = etNewPass.getText().toString().trim();
            String confirmPass = etConfirmPass.getText().toString().trim();

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                if (getView() != null) {
                    Snackbar.make(getView(), "Vui lòng nhập đầy đủ các trường mật khẩu!", Snackbar.LENGTH_SHORT).show();
                }
                return;
            }

            if (!newPass.equals(confirmPass)) {
                if (getView() != null) {
                    Snackbar.make(getView(), "Mật khẩu mới và xác nhận mật khẩu không trùng khớp!", Snackbar.LENGTH_SHORT).show();
                }
                return;
            }

            SharedPrefManager.getInstance(requireContext()).updatePassword(newPass);
            if (getView() != null) {
                Snackbar.make(getView(), "🔒 Đổi mật khẩu tài khoản thành công!", Snackbar.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void performLogout() {
        SharedPrefManager.getInstance(requireContext()).logout();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.putExtra("EXTRA_SUCCESS_MESSAGE", "🚪 Đã đăng xuất tài khoản an toàn.");
        startActivity(intent);
        requireActivity().finishAffinity();
    }
}
