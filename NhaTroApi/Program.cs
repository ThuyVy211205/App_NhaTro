using System.Net;
using Microsoft.EntityFrameworkCore;
using NhaTroApi.Controllers;
using NhaTroApi.Data;
using NhaTroApi.Entities;

var builder = WebApplication.CreateBuilder(args);

// 1. Kết nối SQL Server Database NhaTroDb
builder.Services.AddDbContext<NhaTroDbContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("DefaultConnection")));

builder.Services.AddControllers()
    .AddJsonOptions(options =>
    {
        options.JsonSerializerOptions.ReferenceHandler = System.Text.Json.Serialization.ReferenceHandler.IgnoreCycles;
    });

builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// 2. Cho phép CORS cho Android Client
builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowAll", policy =>
    {
        policy.AllowAnyOrigin().AllowAnyMethod().AllowAnyHeader();
    });
});

// 3. Cấu hình Kestrel mở cổng 5000 chuẩn IPv4 & Loopback
builder.WebHost.ConfigureKestrel(serverOptions =>
{
    serverOptions.Listen(IPAddress.Any, 5000);
});

var app = builder.Build();

// 4. Tự động đồng bộ Database SQL Server & Nạp 10 phòng mẫu (9 Còn trống, 1 Đã đặt P102 cho Phan Thúy Vy)
using (var scope = app.Services.CreateScope())
{
    var services = scope.ServiceProvider;
    try
    {
        var context = services.GetRequiredService<NhaTroDbContext>();
        context.Database.EnsureCreated();

        // Đồng bộ tài khoản Admin
        var adminUser = context.Users.FirstOrDefault(u => u.Email.ToLower() == "admin@nhatro.com");
        if (adminUser == null)
        {
            context.Users.Add(new User
            {
                FullName = "Quản Trị Viên (Admin)",
                Phone = "0900000000",
                Email = "admin@nhatro.com",
                PasswordHash = "admin123",
                Role = "ADMIN",
                CreatedDate = DateTime.Now
            });
            context.SaveChanges();
        }

        // Khách hàng Phan Thúy Vy
        var customerVy = context.Users.FirstOrDefault(u => u.Email.ToLower() == "phanthuyvy@gmail.com");
        if (customerVy == null)
        {
            customerVy = new User
            {
                FullName = "Phan Thúy Vy",
                Phone = "0912345678",
                Email = "phanthuyvy@gmail.com",
                PasswordHash = AuthController.HashPassword("123456"),
                Role = "CUSTOMER",
                CreatedDate = DateTime.Now
            };
            context.Users.Add(customerVy);
            context.SaveChanges();
        }

        // Làm sạch và khởi tạo đúng 10 phòng (9 Còn trống, 1 Đã đặt P102 cho Phan Thúy Vy)
        if (context.Rooms.Count() != 10)
        {
            context.Rooms.RemoveRange(context.Rooms);
            context.SaveChanges();

            context.Rooms.AddRange(
                new Room { RoomCode = "P101", RoomName = "Phòng 101 - Tầng 1", Price = 2500000, Status = "AVAILABLE", Description = "Phòng tầng trệt, máy lạnh inverter, WC riêng sạch sẽ, trang bị sẵn tủ quần áo gỗ, kệ bếp mini. Điện 3.5k/kWh, nước 100k/người.", ImageUrl = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267" },
                new Room { RoomCode = "P102", RoomName = "Phòng 102 - Tầng 1", Price = 2800000, Status = "BOOKED", Description = "Phòng rộng 25m2 có ban công riêng thoáng mát, trang bị máy lạnh, giường nệm cao cấp, bàn học. Đã cọc bởi khách hàng Phan Thúy Vy.", ImageUrl = "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688" },
                new Room { RoomCode = "P201", RoomName = "Phòng 201 - Tầng 2", Price = 3000000, Status = "AVAILABLE", Description = "Phòng góc 2 mặt tiền tầng 2, view siêu đẹp. Full nội thất: máy lạnh, tủ lạnh 150L, máy giặt chung, ban công phơi đồ rộng rãi.", ImageUrl = "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2" },
                new Room { RoomCode = "P202", RoomName = "Phòng 202 - Tầng 2", Price = 3200000, Status = "AVAILABLE", Description = "Phòng VIP tầng 2 full nội thất sang trọng. Trang bị máy lạnh tiết kiệm điện, tivi 43 inch, sofa mini, tủ lạnh, bếp từ.", ImageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f" },
                new Room { RoomCode = "P301", RoomName = "Phòng 301 - Tầng 3", Price = 3500000, Status = "AVAILABLE", Description = "Căn hộ Studio tầng 3 có lối đi riêng. Có gác lửng cao thoáng, máy lạnh, tủ lạnh, máy nước nóng NLMT, ban công rợp bóng mát.", ImageUrl = "https://images.unsplash.com/photo-1493809842364-78817add7ffb" },
                new Room { RoomCode = "P302", RoomName = "Phòng 302 - Tầng 3", Price = 3600000, Status = "AVAILABLE", Description = "Phòng căn hộ cao cấp tầng 3, cửa sổ lớn đón ánh sáng tự nhiên. Full đồ dùng tiện nghi, máy nước nóng, tủ quần áo âm tường.", ImageUrl = "https://images.unsplash.com/photo-1505691938895-1758d7feb511" },
                new Room { RoomCode = "P401", RoomName = "Phòng 401 - Tầng 4", Price = 3800000, Status = "AVAILABLE", Description = "Phòng tầng 4 view thành phố cực đỉnh. Đầy đủ trang thiết bị cao cấp: giường nệm cao su, máy lạnh 1.5HP, tủ lạnh 2 cánh.", ImageUrl = "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af" },
                new Room { RoomCode = "P402", RoomName = "Phòng 402 - Tầng 4", Price = 3900000, Status = "AVAILABLE", Description = "Phòng đôi rộng rãi thoáng mát tầng 4. Thích hợp nhóm bạn hoặc gia đình ở 2-3 người. Đã trang bị bàn làm việc rộng rãi.", ImageUrl = "https://images.unsplash.com/photo-1598928506311-c55ded91a20c" },
                new Room { RoomCode = "P501", RoomName = "Phòng 501 - Tầng 5 Penthouse", Price = 4200000, Status = "AVAILABLE", Description = "Căn Penthouse tầng 5 đẳng cấp, ban công siêu rộng trồng hoa hóng gió. Nội thất gỗ sồi cao cấp, hệ thống đèn mờ lãng mạn.", ImageUrl = "https://images.unsplash.com/photo-1502005229762-cf1b2da7c5d6" },
                new Room { RoomCode = "P502", RoomName = "Phòng 502 - Tầng 5 Penthouse", Price = 4500000, Status = "AVAILABLE", Description = "Phòng VIP1Penthouse tầng 5 đỉnh nhất tòa nhà. Tầm nhìn 360 độ, trang bị bồn tắm nằm, tivi 55 inch 4K, tủ lạnh 200L, bếp từ đôi.", ImageUrl = "https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd" }
            );
            context.SaveChanges();
        }
    }
    catch (Exception ex)
    {
        Console.WriteLine("Lỗi khởi tạo Database SQL Server: " + ex.Message);
    }
}

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseCors("AllowAll");
app.UseAuthorization();
app.MapControllers();

app.Run();
