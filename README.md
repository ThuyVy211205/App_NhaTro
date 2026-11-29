🏠 App Nhà Trọ – Ứng dụng đặt phòng và quản lý nhà trọ

App_NhaTro là ứng dụng Android hỗ trợ tìm kiếm, đặt phòng và quản lý hoạt động kinh doanh nhà trọ. Hệ thống hướng đến việc kết nối nhu cầu thuê phòng của khách hàng với hoạt động quản lý của chủ nhà trọ, giúp quá trình tìm phòng, gửi yêu cầu đặt phòng và thanh toán được thực hiện thuận tiện hơn.

Bên cạnh chức năng dành cho khách hàng, ứng dụng còn hỗ trợ quản lý thông tin phòng, theo dõi trạng thái phòng và thống kê tình hình hoạt động. Dự án được xây dựng với ứng dụng Android sử dụng Java, tổ chức mã nguồn theo mô hình MVC và có thành phần Backend, cơ sở dữ liệu SQL Server trong repository.

✨ Chức năng chính

1. Quản lý tài khoản
- Hỗ trợ phân biệt vai trò người dùng, bao gồm quản trị viên (Admin) và khách hàng (Customer).
- Quản lý thông tin tài khoản.
- Phân chia chức năng theo vai trò sử dụng trong hệ thống.

2. Tìm kiếm và xem thông tin phòng trọ
- Hiển thị danh sách phòng trọ.
- Xem thông tin chi tiết của từng phòng.
- Tìm kiếm phòng theo mã phòng và tên phòng.
- Lọc phòng theo trạng thái.
- Theo dõi thông tin giá thuê và mô tả phòng.

3. Đặt phòng
- Cho phép khách hàng lựa chọn phòng có nhu cầu thuê.
- Thực hiện quy trình gửi yêu cầu đặt phòng trên ứng dụng.
- Hỗ trợ quản lý thông tin đặt phòng.
- Theo dõi tình trạng đặt phòng và trạng thái phòng tương ứng.

4. Thanh toán
- Hỗ trợ thực hiện thanh toán cho quá trình đặt phòng.
- Ghi nhận thông tin liên quan đến giao dịch thanh toán.
- Hỗ trợ theo dõi trạng thái thanh toán.
- Kết hợp với quy trình đặt phòng để quản lý thông tin thuê phòng.

5. Quản lý phòng trọ
- Thêm phòng trọ mới.
- Chỉnh sửa thông tin phòng.
- Xóa phòng trọ.
- Quản lý mã phòng, tên phòng, giá thuê, mô tả và hình ảnh.
- Theo dõi trạng thái phòng như còn trống hoặc đã được đặt.

6. Tìm kiếm, lọc và thống kê
- Tìm kiếm phòng theo mã phòng, tên phòng, người thuê hoặc số điện thoại.
- Lọc danh sách phòng theo trạng thái.
- Thống kê tổng số phòng.
- Thống kê số phòng còn trống và số phòng đã thuê.
- Theo dõi doanh thu từ hoạt động kinh doanh nhà trọ.

🏗️ Kiến trúc hệ thống

Dự án được tổ chức thành các thành phần chính nhằm phân chia nhiệm vụ xử lý giữa ứng dụng Android, Backend và cơ sở dữ liệu.

Android Application: Cung cấp giao diện để người dùng tương tác với hệ thống, thực hiện các thao tác tìm kiếm phòng, đặt phòng, thanh toán và quản lý thông tin.

Backend API: Đảm nhiệm việc tiếp nhận và xử lý các yêu cầu từ ứng dụng, hỗ trợ trao đổi dữ liệu giữa phía Android và cơ sở dữ liệu.

Database: Sử dụng Microsoft SQL Server để tổ chức và lưu trữ dữ liệu phục vụ hoạt động của hệ thống.

Ở phía Android, mã nguồn được tổ chức theo mô hình MVC:
- Model: Đại diện cho các đối tượng dữ liệu của ứng dụng.
- View: Hiển thị giao diện và tiếp nhận thao tác từ người dùng.
- Controller: Tiếp nhận và xử lý các thao tác, điều phối dữ liệu giữa Model và View.

📂 Cấu trúc repository
App_NhaTro/
│
├── NhaTroApi/              # Thành phần Backend API
│
├── NhaTroApp/              # Dự án Android
│
├── app/                    # Thư mục ứng dụng Android tại repository
│
├── gradle/
│   └── wrapper/
│
├── HUONG_DAN.md            # Hướng dẫn mở và sử dụng ứng dụng
│
├── NhaTroDb_Script.sql     # Script cơ sở dữ liệu SQL Server
│
├── build.gradle
├── settings.gradle
├── gradle.properties
│
└── README.md

Lưu ý: Repository hiện có nhiều thư mục liên quan đến ứng dụng Android. Khi mở dự án, cần chọn đúng thư mục chứa file `settings.gradle` theo hướng dẫn trong `HUONG_DAN.md`.*

⚙️ Yêu cầu môi trường

Để cài đặt và chạy dự án, cần chuẩn bị:
- Android Studio.
- JDK 17.
- Android SDK phù hợp với cấu hình dự án.
- Máy ảo Android (AVD) hoặc thiết bị Android thật.
- Microsoft SQL Server nếu triển khai cơ sở dữ liệu.
- Môi trường chạy Backend tương ứng với cấu hình trong thư mục `NhaTroApi`.

🚀 Hướng dẫn cài đặt

Bước 1: Clone repository

git clone https://github.com/ThuyVy211205/App_NhaTro.git

Bước 2: Mở dự án Android
Khởi động Android Studio, chọn:
File → Open
Sau đó chọn thư mục `NhaTroApp` chứa file `settings.gradle`.

Bước 3: Đồng bộ Gradle
Chờ Android Studio thực hiện Gradle Sync và tải các thư viện cần thiết. Đảm bảo quá trình đồng bộ hoàn tất trước khi chạy ứng dụng.

Bước 4: Chuẩn bị Backend và cơ sở dữ liệu
- Mở thư mục `NhaTroApi` để kiểm tra cấu hình và hướng dẫn chạy Backend.
- Sử dụng SQL Server để chuẩn bị cơ sở dữ liệu theo cấu trúc dự án.
- Kiểm tra cấu hình kết nối giữa Backend và SQL Server.
- Cập nhật địa chỉ API trong ứng dụng Android phù hợp với môi trường chạy thực tế.

Bước 5: Chạy ứng dụng Android
- Khởi động máy ảo Android hoặc kết nối điện thoại thật.
- Nếu sử dụng điện thoại thật, bật USB Debugging.
- Chọn thiết bị chạy và nhấn **Run** trong Android Studio.

🔄 Quy trình sử dụng tổng quan

Đối với khách hàng:
1. Truy cập ứng dụng và sử dụng các chức năng dành cho khách hàng.
2. Xem danh sách phòng trọ và tìm kiếm phòng theo nhu cầu.
3. Xem thông tin chi tiết của phòng muốn thuê.
4. Thực hiện quy trình đặt phòng.
5. Tiến hành thanh toán theo phương thức được hệ thống hỗ trợ.
6. Theo dõi thông tin và trạng thái đặt phòng.

Đối với quản trị viên:
1. Truy cập các chức năng quản trị.
2. Quản lý thông tin phòng trọ.
3. Theo dõi trạng thái phòng và tình hình đặt phòng.
4. Quản lý thông tin liên quan đến hoạt động thanh toán.
5. Theo dõi số lượng phòng và doanh thu thông qua chức năng thống kê.

🔮 Định hướng phát triển
Trong các phiên bản tiếp theo, dự án có thể tiếp tục được hoàn thiện theo các hướng:
- Nâng cao trải nghiệm tìm kiếm và lựa chọn phòng trọ.
- Hoàn thiện quy trình quản lý đặt phòng và thanh toán.
- Tăng cường khả năng theo dõi lịch sử giao dịch.
- Cải thiện giao diện và trải nghiệm người dùng.
- Nâng cao khả năng bảo mật và kiểm soát quyền truy cập.
- Mở rộng chức năng thống kê, báo cáo hoạt động kinh doanh.

👩‍💻 Tác giả
Phan Thúy Vy

GitHub: [ThuyVy211205](https://github.com/ThuyVy211205)
Repository: [App_NhaTro](https://github.com/ThuyVy211205/App_NhaTro)

Dự án được xây dựng phục vụ mục đích học tập và nghiên cứu.
