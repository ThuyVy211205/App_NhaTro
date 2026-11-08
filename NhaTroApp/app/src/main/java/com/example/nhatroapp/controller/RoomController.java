package com.example.nhatroapp.controller;

import com.example.nhatroapp.model.Room;

import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER – Xử lý toàn bộ logic nghiệp vụ:
 *  - Quản lý danh sách phòng (List – lưu tạm bộ nhớ)
 *  - Thực hiện CRUD: thêm, sửa, xóa, tìm kiếm, lọc
 *  - Singleton pattern để chia sẻ dữ liệu toàn ứng dụng
 */
public class RoomController {

    // ── Singleton ──
    private static RoomController instance;

    public static RoomController getInstance() {
        if (instance == null) {
            instance = new RoomController();
        }
        return instance;
    }

    // ── Dữ liệu (lưu tạm bộ nhớ) ──
    private final List<Room> roomList = new ArrayList<>();

    private RoomController() {
        // Dữ liệu mẫu để demo
        roomList.add(new Room("P101", "Phòng 101", 2500000, false, "", "", "Gần cầu thang"));
        roomList.add(new Room("P102", "Phòng 102", 2500000, true, "Nguyễn Văn An", "0912345678", ""));
        roomList.add(new Room("P103", "Phòng 103", 3000000, true, "Trần Thị Bình", "0987654321", "Có ban công"));
        roomList.add(new Room("P201", "Phòng 201", 3000000, false, "", "", "Tầng 2, view đẹp"));
        roomList.add(new Room("P202", "Phòng 202", 3500000, true, "Lê Văn Cường", "0909090909", "Phòng góc"));
    }

    // ── CREATE ──
    /** Thêm phòng mới vào danh sách */
    public void addRoom(Room room) {
        roomList.add(room);
    }

    // ── READ ──
    /** Trả về toàn bộ danh sách phòng */
    public List<Room> getRoomList() {
        return roomList;
    }

    /** Lấy phòng theo vị trí index */
    public Room getRoomAt(int index) {
        return roomList.get(index);
    }

    /** Lấy index thực trong roomList từ đối tượng Room */
    public int indexOf(Room room) {
        return roomList.indexOf(room);
    }

    // ── UPDATE ──
    /** Cập nhật phòng tại vị trí index */
    public void updateRoom(int index, Room updatedRoom) {
        roomList.set(index, updatedRoom);
    }

    // ── DELETE ──
    /** Xóa phòng tại vị trí index */
    public void deleteRoom(int index) {
        roomList.remove(index);
    }

    // ── SEARCH & FILTER (Nâng cao) ──
    /**
     * Lọc danh sách theo từ khóa và trạng thái
     * @param keyword Từ khóa tìm kiếm (mã phòng, tên phòng, tên người thuê, SĐT)
     * @param filter  0 = Tất cả | 1 = Còn trống | 2 = Đã thuê
     * @return Danh sách phòng thỏa điều kiện
     */
    public List<Room> searchAndFilter(String keyword, int filter) {
        List<Room> result = new ArrayList<>();
        String kw = keyword.toLowerCase().trim();

        for (Room r : roomList) {
            boolean matchKeyword = kw.isEmpty()
                    || r.getMaPhong().toLowerCase().contains(kw)
                    || r.getTenPhong().toLowerCase().contains(kw)
                    || r.getTenNguoiThue().toLowerCase().contains(kw)
                    || r.getSoDienThoai().contains(kw);

            boolean matchFilter = (filter == 0)
                    || (filter == 1 && !r.isOccupied())
                    || (filter == 2 && r.isOccupied());

            if (matchKeyword && matchFilter) {
                result.add(r);
            }
        }
        return result;
    }

    // ── THỐNG KÊ (Nâng cao) ──
    /** Đếm số phòng còn trống */
    public int countEmpty() {
        int count = 0;
        for (Room r : roomList) {
            if (!r.isOccupied()) count++;
        }
        return count;
    }

    /** Đếm số phòng đã thuê */
    public int countOccupied() {
        return roomList.size() - countEmpty();
    }

    /** Tổng doanh thu từ các phòng đang thuê */
    public double tongDoanhThu() {
        double total = 0;
        for (Room r : roomList) {
            if (r.isOccupied()) total += r.getGiaThue();
        }
        return total;
    }

    // ── VALIDATE ──
    /** Kiểm tra mã phòng đã tồn tại chưa (tránh trùng). excludeIndex = vị trí đang sửa (-1 nếu thêm mới) */
    public boolean isMaPhongExist(String maPhong, int excludeIndex) {
        for (int i = 0; i < roomList.size(); i++) {
            if (i == excludeIndex) continue;
            if (roomList.get(i).getMaPhong().equalsIgnoreCase(maPhong)) return true;
        }
        return false;
    }
}
