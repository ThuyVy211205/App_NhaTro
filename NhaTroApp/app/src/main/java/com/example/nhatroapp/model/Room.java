package com.example.nhatroapp.model;

/**
 * MODEL – Đại diện cho 1 phòng trọ
 * Không chứa logic xử lý, chỉ lưu dữ liệu.
 */
public class Room {

    private String maPhong;       // Mã phòng (VD: P101)
    private String tenPhong;      // Tên phòng (VD: Phòng 101)
    private double giaThue;       // Giá thuê (VND/tháng)
    private boolean occupied;     // true = Đã thuê | false = Còn trống
    private String tenNguoiThue;  // Tên người thuê (để trống nếu còn trống)
    private String soDienThoai;   // Số điện thoại người thuê
    private String ghiChu;        // Ghi chú thêm

    // ── Constructor đầy đủ ──
    public Room(String maPhong, String tenPhong, double giaThue, boolean occupied,
                String tenNguoiThue, String soDienThoai, String ghiChu) {
        this.maPhong      = maPhong;
        this.tenPhong     = tenPhong;
        this.giaThue      = giaThue;
        this.occupied     = occupied;
        this.tenNguoiThue = tenNguoiThue;
        this.soDienThoai  = soDienThoai;
        this.ghiChu       = ghiChu;
    }

    // ── Getters ──
    public String getMaPhong()      { return maPhong; }
    public String getTenPhong()     { return tenPhong; }
    public double getGiaThue()      { return giaThue; }
    public boolean isOccupied()     { return occupied; }
    public String getTenNguoiThue() { return tenNguoiThue; }
    public String getSoDienThoai()  { return soDienThoai; }
    public String getGhiChu()       { return ghiChu; }

    // ── Setters ──
    public void setMaPhong(String maPhong)           { this.maPhong = maPhong; }
    public void setTenPhong(String tenPhong)         { this.tenPhong = tenPhong; }
    public void setGiaThue(double giaThue)           { this.giaThue = giaThue; }
    public void setOccupied(boolean occupied)        { this.occupied = occupied; }
    public void setTenNguoiThue(String tenNguoiThue) { this.tenNguoiThue = tenNguoiThue; }
    public void setSoDienThoai(String soDienThoai)   { this.soDienThoai = soDienThoai; }
    public void setGhiChu(String ghiChu)             { this.ghiChu = ghiChu; }

    // Tiện ích hiển thị giá dạng "2,500,000 đ"
    public String getGiaThueChuoiDep() {
        return String.format(java.util.Locale.US, "%,.0f đ", giaThue);
    }

    // Trạng thái dạng chuỗi
    public String getTinhTrangText() {
        return occupied ? "Đã thuê" : "Còn trống";
    }
}
