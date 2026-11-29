package com.example.nhatroapp.repository;

import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Booking;
import com.example.nhatroapp.model.Room;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * REPOSITORY – Quản lý Đơn đặt phòng chung giữa Khách Hàng và Admin.
 * Lưu giữ 1 đơn đặt cọc duy nhất của khách hàng Phan Thúy Vy cho Phòng P102.
 */
public class BookingRepository {

    private static BookingRepository instance;
    private final List<Booking> bookingList = new ArrayList<>();

    public static synchronized BookingRepository getInstance() {
        if (instance == null) {
            instance = new BookingRepository();
        }
        return instance;
    }

    private BookingRepository() {
        initDefaultBookings();
    }

    private void initDefaultBookings() {
        bookingList.clear();

        // Đơn duy nhất: Phan Thúy Vy -> Phòng P102 -> Status PAID (Đã đặt cọc 30% = 840,000 đ)
        Booking b1 = new Booking();
        b1.setId(1);
        b1.setUserId(2);
        b1.setUserName("Phan Thúy Vy");
        b1.setUserPhone("0912345678");
        b1.setRoomId(2);
        b1.setRoomCode("P102");
        b1.setRoomName("Phòng 102 - Tầng 1");
        b1.setPrice(2800000);
        b1.setDepositAmount(840000);
        b1.setBookingDate("2026-02-22 10:30");
        b1.setStatus("PAID");
        b1.setPaymentStatus("SUCCESS");
        bookingList.add(b1);
    }

    public List<Booking> getAllBookings() {
        return bookingList;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookingList) {
            if (b.getUserId() == userId) {
                result.add(b);
            }
        }
        return result;
    }

    public Booking createBooking(int userId, String userName, String userPhone, Room room, String paymentMethod) {
        int newId = bookingList.size() + 1;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String now = sdf.format(new Date());

        double deposit = Math.round(room.getPrice() * 0.3);

        Booking booking = new Booking();
        booking.setId(newId);
        booking.setUserId(userId);
        booking.setUserName(userName);
        booking.setUserPhone(userPhone);
        booking.setRoomId(room.getId());
        booking.setRoomCode(room.getRoomCode());
        booking.setRoomName(room.getRoomName());
        booking.setPrice(room.getPrice());
        booking.setDepositAmount(deposit);
        booking.setBookingDate(now);
        booking.setStatus("PAID");
        booking.setPaymentStatus("SUCCESS");

        bookingList.add(0, booking);

        // Cập nhật trạng thái phòng thành BOOKED (Đã đặt)
        room.setStatus("BOOKED");
        RoomController.getInstance().updateRoomStatus(room.getId(), "BOOKED");

        return booking;
    }

    public void approveBooking(int bookingId) {
        for (Booking b : bookingList) {
            if (b.getId() == bookingId) {
                b.setStatus("PAID");
                b.setPaymentStatus("SUCCESS");
                RoomController.getInstance().updateRoomStatus(b.getRoomId(), "BOOKED");
                break;
            }
        }
    }

    public void rejectBooking(int bookingId) {
        for (Booking b : bookingList) {
            if (b.getId() == bookingId) {
                b.setStatus("CANCELLED");
                RoomController.getInstance().updateRoomStatus(b.getRoomId(), "AVAILABLE");
                break;
            }
        }
    }

    public int countPendingBookings() {
        int count = 0;
        for (Booking b : bookingList) {
            if ("PENDING_PAYMENT".equalsIgnoreCase(b.getStatus()) || "PENDING".equalsIgnoreCase(b.getStatus())) {
                count++;
            }
        }
        return count;
    }
}
