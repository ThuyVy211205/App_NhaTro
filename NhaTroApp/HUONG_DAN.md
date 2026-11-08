# Quản Lý Nhà Trọ – Android (Java, MVC)

## Cách chạy
1. Cài **Android Studio** (bản mới, có JDK 17 đi kèm).
2. `File > Open` → chọn thư mục `NhaTroApp` (thư mục chứa `settings.gradle`).
3. Đợi Gradle Sync xong (cần Internet lần đầu). Nếu Studio hỏi nâng cấp Gradle/AGP → bấm đồng ý.
4. Chọn máy ảo (AVD) hoặc điện thoại thật (bật USB debugging) → bấm nút Run.

## Thao tác trong app
- Nút (+): thêm phòng | Chạm vào phòng: sửa | Nhấn giữ: xóa
- Ô tìm kiếm + Spinner: tìm theo mã/tên/người thuê/SĐT, lọc trạng thái
- Thanh trên cùng: thống kê tổng/trống/đã thuê/doanh thu

## Cấu trúc
model/Room.java · controller/RoomController.java (Singleton) ·
view/MainActivity.java · view/AddEditRoomActivity.java · view/RoomAdapter.java
(Dữ liệu lưu trong bộ nhớ, thoát app sẽ mất.)
