package com.example.nhatroapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.nhatroapp.model.User;

/**
 * UTILS – Quản lý phiên đăng nhập hiện tại (Session Management ONLY).
 * Hỗ trợ lưu giữ đường dẫn Ảnh đại diện AvatarUrl.
 */
public class SharedPrefManager {

    private static final String SHARED_PREF_NAME = "nhatroapp_shared_pref";
    private static final String KEY_ID = "key_id";
    private static final String KEY_FULL_NAME = "key_full_name";
    private static final String KEY_PHONE = "key_phone";
    private static final String KEY_EMAIL = "key_email";
    private static final String KEY_ROLE = "key_role";
    private static final String KEY_AVATAR = "key_avatar";
    private static final String KEY_TOKEN = "key_token";

    private static SharedPrefManager instance;
    private final Context context;

    private SharedPrefManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }

    public void saveUser(User user) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_ID, user.getId());
        editor.putString(KEY_FULL_NAME, user.getFullName());
        editor.putString(KEY_PHONE, user.getPhone());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_ROLE, user.getRole() != null ? user.getRole() : "CUSTOMER");
        editor.putString(KEY_AVATAR, user.getAvatarUrl() != null ? user.getAvatarUrl() : "");
        editor.putString(KEY_TOKEN, user.getToken() != null ? user.getToken() : "");
        editor.apply();
    }

    public void updateProfile(String fullName, String phone, String email, String avatarUrl) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_EMAIL, email);
        if (avatarUrl != null && !avatarUrl.isEmpty()) {
            editor.putString(KEY_AVATAR, avatarUrl);
        }
        editor.apply();
    }

    public void updatePassword(String newPassword) {
        // Password update handles via API
    }

    public boolean isLoggedIn() {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getInt(KEY_ID, -1) != -1;
    }

    public User getUser() {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        int id = sharedPreferences.getInt(KEY_ID, -1);
        if (id == -1) {
            return null;
        }
        return new User(
                id,
                sharedPreferences.getString(KEY_FULL_NAME, ""),
                sharedPreferences.getString(KEY_PHONE, ""),
                sharedPreferences.getString(KEY_EMAIL, ""),
                "",
                sharedPreferences.getString(KEY_ROLE, "CUSTOMER"),
                sharedPreferences.getString(KEY_AVATAR, ""),
                sharedPreferences.getString(KEY_TOKEN, "")
        );
    }

    public void logout() {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}
