package com.example.nhatroapp.controller;

import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.model.Tenant;

import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER – Quản lý danh sách 10 phòng trọ bộ đệm:
 * 9 phòng Còn trống, 1 phòng P102 Đã đặt cọc cho khách hàng Phan Thúy Vy.
 */
public class RoomController {

    private static RoomController instance;

    public static RoomController getInstance() {
        if (instance == null) {
            instance = new RoomController();
        }
        return instance;
    }

    private final List<Room> roomList = new ArrayList<>();

    private RoomController() {
        initDefaultRooms();
    }

    private void initDefaultRooms() {
        roomList.clear();

        // P101 - AVAILABLE
        roomList.add(new Room(1, "P101", "Phòng 101 - Tầng 1", 2500000, "AVAILABLE", "Phòng tầng trệt, máy lạnh inverter, WC riêng sạch sẽ, trang bị sẵn tủ quần áo gỗ, kệ bếp mini. Điện 3.5k/kWh, nước 100k/người.", "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267", null));

        // P102 - BOOKED (Khách hàng Phan Thúy Vy)
        Tenant tenantVy = new Tenant(1, "Phan Thúy Vy", "0912345678", "012345678901", "123 Lê Lợi, Hà Nội", 2);
        roomList.add(new Room(2, "P102", "Phòng 102 - Tầng 1", 2800000, "BOOKED", "Phòng rộng 25m2 có ban công riêng thoáng mát, trang bị máy lạnh, giường nệm cao cấp, bàn học. Đã cọc bởi khách hàng Phan Thúy Vy.", "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688", tenantVy));

        // P201 đến P502 - AVAILABLE (8 phòng còn lại)
        roomList.add(new Room(3, "P201", "Phòng 201 - Tầng 2", 3000000, "AVAILABLE", "Phòng góc 2 mặt tiền tầng 2, view siêu đẹp. Full nội thất: máy lạnh, tủ lạnh 150L, máy giặt chung, ban công phơi đồ rộng rãi.", "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2", null));
        roomList.add(new Room(4, "P202", "Phòng 202 - Tầng 2", 3200000, "AVAILABLE", "Phòng VIP tầng 2 full nội thất sang trọng. Trang bị máy lạnh tiết kiệm điện, tivi 43 inch, sofa mini, tủ lạnh, bếp từ.", "https://images.unsplash.com/photo-1513694203232-719a280e022f", null));
        roomList.add(new Room(5, "P301", "Phòng 301 - Tầng 3", 3500000, "AVAILABLE", "Căn hộ Studio tầng 3 có lối đi riêng. Có gác lửng cao thoáng, máy lạnh, tủ lạnh, máy nước nóng NLMT, ban công rợp bóng mát.", "https://images.unsplash.com/photo-1493809842364-78817add7ffb", null));
        roomList.add(new Room(6, "P302", "Phòng 302 - Tầng 3", 3600000, "AVAILABLE", "Phòng căn hộ cao cấp tầng 3, cửa sổ lớn đón ánh sáng tự nhiên. Full đồ dùng tiện nghi, máy nước nóng, tủ quần áo âm tường.", "https://images.unsplash.com/photo-1505691938895-1758d7feb511", null));
        roomList.add(new Room(7, "P401", "Phòng 401 - Tầng 4", 3800000, "AVAILABLE", "Phòng tầng 4 view thành phố cực đỉnh. Đầy đủ trang thiết bị cao cấp: giường nệm cao su, máy lạnh 1.5HP, tủ lạnh 2 cánh.", "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af", null));
        roomList.add(new Room(8, "P402", "Phòng 402 - Tầng 4", 3900000, "AVAILABLE", "Phòng đôi rộng rãi thoáng mát tầng 4. Thích hợp nhóm bạn hoặc gia đình ở 2-3 người. Đã trang bị bàn làm việc rộng rãi.", "https://images.unsplash.com/photo-1598928506311-c55ded91a20c", null));
        roomList.add(new Room(9, "P501", "Phòng 501 - Tầng 5 Penthouse", 4200000, "AVAILABLE", "Căn Penthouse tầng 5 đẳng cấp, ban công siêu rộng trồng hoa hóng gió. Nội thất gỗ sồi cao cấp, hệ thống đèn mờ lãng mạn.", "https://images.unsplash.com/photo-1502005229762-cf1b2da7c5d6", null));
        roomList.add(new Room(10, "P502", "Phòng 502 - Tầng 5 Penthouse", 4500000, "AVAILABLE", "Phòng VIP Penthouse tầng 5 đỉnh nhất tòa nhà. Tầm nhìn 360 độ, trang bị bồn tắm nằm, tivi 55 inch 4K, tủ lạnh 200L, bếp từ đôi.", "https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd", null));
    }

    public void setRoomList(List<Room> rooms) {
        if (rooms != null && !rooms.isEmpty()) {
            this.roomList.clear();
            this.roomList.addAll(rooms);
        }
    }

    public void addRoom(Room room) {
        roomList.add(room);
    }

    public List<Room> getRoomList() {
        return roomList;
    }

    public Room getRoomAt(int index) {
        if (index >= 0 && index < roomList.size()) {
            return roomList.get(index);
        }
        return null;
    }

    public Room getRoomById(int id) {
        for (Room r : roomList) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    public int indexOf(Room room) {
        return roomList.indexOf(room);
    }

    public void updateRoom(int index, Room updatedRoom) {
        if (index >= 0 && index < roomList.size()) {
            roomList.set(index, updatedRoom);
        }
    }

    public void updateRoomStatus(int roomId, String status) {
        for (Room r : roomList) {
            if (r.getId() == roomId) {
                r.setStatus(status);
                break;
            }
        }
    }

    public void deleteRoom(int index) {
        if (index >= 0 && index < roomList.size()) {
            roomList.remove(index);
        }
    }

    public List<Room> searchAndFilter(String keyword, int filter) {
        List<Room> result = new ArrayList<>();
        String kw = keyword.toLowerCase().trim();

        for (Room r : roomList) {
            boolean matchKeyword = kw.isEmpty()
                    || (r.getRoomCode() != null && r.getRoomCode().toLowerCase().contains(kw))
                    || (r.getRoomName() != null && r.getRoomName().toLowerCase().contains(kw));

            boolean matchFilter = (filter == 0)
                    || (filter == 1 && r.isAvailable())
                    || (filter == 2 && r.isBooked())
                    || (filter == 3 && r.isOccupied());

            if (matchKeyword && matchFilter) {
                result.add(r);
            }
        }
        return result;
    }

    public int countEmpty() {
        int count = 0;
        for (Room r : roomList) {
            if (r.isAvailable()) count++;
        }
        return count;
    }

    public int countBooked() {
        int count = 0;
        for (Room r : roomList) {
            if (r.isBooked()) count++;
        }
        return count;
    }

    public int countOccupied() {
        int count = 0;
        for (Room r : roomList) {
            if (r.isOccupied()) count++;
        }
        return count;
    }

    public double tongDoanhThu() {
        double total = 0;
        for (Room r : roomList) {
            if (r.isOccupied() || r.isBooked()) total += r.getPrice();
        }
        return total;
    }

    public boolean isMaPhongExist(String maPhong, int excludeIndex) {
        for (int i = 0; i < roomList.size(); i++) {
            if (i == excludeIndex) continue;
            if (roomList.get(i).getRoomCode() != null && roomList.get(i).getRoomCode().equalsIgnoreCase(maPhong)) {
                return true;
            }
        }
        return false;
    }
}
