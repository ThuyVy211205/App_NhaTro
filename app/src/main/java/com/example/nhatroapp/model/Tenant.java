package com.example.nhatroapp.model;

import java.io.Serializable;

/**
 * MODEL – Đại diện người thuê trọ (Tenant)
 */
public class Tenant implements Serializable {

    private int id;
    private String fullName;
    private String phone;
    private String cccd;
    private String address;
    private Integer roomId;

    public Tenant() {}

    public Tenant(int id, String fullName, String phone, String cccd, String address, Integer roomId) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.cccd = cccd;
        this.address = address;
        this.roomId = roomId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getRoomId() { return roomId; }
    public void setRoomId(Integer roomId) { this.roomId = roomId; }
}
