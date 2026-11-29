﻿-- =================================================================
-- HỆ THỐNG ĐẶT PHÒNG VÀ QUẢN LÝ NHÀ TRỌ - SQL SERVER DATABASE SCRIPT
-- Database Name: NhaTroDB
-- SQL Server Instance: DESKTOP-AQG03EF\SQL2019
-- =================================================================

USE NhaTroDb;
GO

-- 1. TỰ ĐỘNG BỔ SUNG CỘT AVATARURL VÀO BẢNG USERS NẾU THIẾU
IF EXISTS (SELECT * FROM sys.tables WHERE name = 'Users')
   AND NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'Users') AND name = 'AvatarUrl')
BEGIN
    ALTER TABLE Users ADD AvatarUrl NVARCHAR(500) NULL;
END
GO

-- 2. TẠO TÀI KHOẢN ADMIN & KHÁCH HÀNG PHAN THÚY VY
IF NOT EXISTS (SELECT * FROM Users WHERE Email = 'admin@nhatro.com')
BEGIN
    INSERT INTO Users (FullName, Phone, Email, PasswordHash, Role, CreatedDate)
    VALUES (N'Quản Trị Viên (Admin)', '0900000000', 'admin@nhatro.com', 'admin123', 'ADMIN', GETDATE());
END

IF NOT EXISTS (SELECT * FROM Users WHERE Email = 'phanthuyvy@gmail.com')
BEGIN
    INSERT INTO Users (FullName, Phone, Email, PasswordHash, Role, CreatedDate)
    VALUES (N'Phan Thúy Vy', '0912345678', 'phanthuyvy@gmail.com', '123456', 'CUSTOMER', GETDATE());
END
GO

-- 3. BẢNG ROOMS (DANH SÁCH 10 PHÒNG TRỌ)
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'Rooms')
BEGIN
    CREATE TABLE Rooms (
        Id INT IDENTITY(1,1) PRIMARY KEY,
        RoomCode NVARCHAR(20) NOT NULL UNIQUE,
        RoomName NVARCHAR(100) NOT NULL,
        Price DECIMAL(18,2) NOT NULL DEFAULT 0,
        Description NVARCHAR(MAX) NULL,
        ImageUrl NVARCHAR(500) NULL,
        Status NVARCHAR(20) NOT NULL DEFAULT N'AVAILABLE', -- AVAILABLE | BOOKED
        CreatedDate DATETIME2 NOT NULL DEFAULT GETDATE()
    );
END
GO
