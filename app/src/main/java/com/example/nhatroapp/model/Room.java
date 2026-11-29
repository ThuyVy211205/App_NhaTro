package com.example.nhatroapp.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * MODEL – Đại diện phòng trọ với 3 Trạng Thái Chuẩn:
 * 1. AVAILABLE = 🟢 Còn trống
 * 2. BOOKED    = 🟠 Đã đặt (Khách đặt chờ duyệt/thanh toán)
 * 3. OCCUPIED  = 🔴 Đang thuê (Admin đã duyệt cho ở)
 */
public class Room implements Serializable {

    private int id;
    private String roomCode;
    private String roomName;
    private double price;
    private String description;
    private String imageUrl;
    private String status; // AVAILABLE | BOOKED | OCCUPIED
    private String createdDate;
    private Tenant tenant;

    public Room() {}

    public Room(int id, String roomCode, String roomName, double price, String status,
                String description, String imageUrl, Tenant tenant) {
        this.id          = id;
        this.roomCode    = roomCode;
        this.roomName    = roomName;
        this.price       = price;
        this.status      = status;
        this.description = description;
        this.imageUrl    = imageUrl;
        this.tenant      = tenant;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    public Tenant getTenant() { return tenant; }
    public void setTenant(Tenant tenant) { this.tenant = tenant; }

    public boolean isBooked() {
        return "BOOKED".equalsIgnoreCase(status);
    }

    public boolean isOccupied() {
        return "OCCUPIED".equalsIgnoreCase(status);
    }

    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(status) || status == null;
    }

    public String getGiaThueChuoiDep() {
        return String.format(Locale.US, "%,.0f đ", price);
    }

    public String getTinhTrangText() {
        if (isBooked()) return "Đã đặt";
        if (isOccupied()) return "Đang thuê";
        return "Còn trống";
    }
}
