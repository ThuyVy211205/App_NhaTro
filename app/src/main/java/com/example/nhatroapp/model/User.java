package com.example.nhatroapp.model;

import java.io.Serializable;

/**
 * MODEL – Đại diện Người dùng (Enterprise User Entity)
 * Hỗ trợ lưu trữ ảnh đại diện AvatarUrl.
 */
public class User implements Serializable {

    private int id;
    private String fullName;
    private String phone;
    private String email;
    private String password;
    private String role; // ADMIN | CUSTOMER
    private String avatarUrl;
    private String token; // JWT Authentication Token

    public User() {}

    public User(int id, String fullName, String phone, String email, String password, String role, String avatarUrl, String token) {
        this.id        = id;
        this.fullName  = fullName;
        this.phone     = phone;
        this.email     = email;
        this.password  = password;
        this.role      = role;
        this.avatarUrl = avatarUrl;
        this.token     = token;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
