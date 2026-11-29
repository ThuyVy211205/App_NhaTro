package com.example.nhatroapp.api;

import com.example.nhatroapp.model.Booking;
import com.example.nhatroapp.model.Payment;
import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RoomApiService {

    // --- AUTHENTICATION & PROFILE API ---
    @POST("auth/register")
    Call<User> register(@Body User user);

    @POST("auth/login")
    Call<User> login(@Body User user);

    @PUT("auth/profile")
    Call<User> updateProfile(@Body User user);

    // --- ROOMS API ---
    @GET("rooms")
    Call<List<Room>> getAllRooms();

    @GET("rooms")
    Call<List<Room>> getRoomsByStatus(@Query("status") String status);

    @GET("rooms/{id}")
    Call<Room> getRoomById(@Path("id") int id);

    @POST("rooms")
    Call<Room> createRoom(@Body Room room);

    @PUT("rooms/{id}")
    Call<Void> updateRoom(@Path("id") int id, @Body Room room);

    @DELETE("rooms/{id}")
    Call<Void> deleteRoom(@Path("id") int id);

    // --- BOOKINGS API ---
    @GET("bookings")
    Call<List<Booking>> getAllBookings();

    @GET("bookings")
    Call<List<Booking>> getBookingsByUser(@Query("userId") int userId);

    @POST("bookings")
    Call<Booking> createBooking(@Body Booking booking);

    @PUT("bookings/approve")
    Call<Void> approveBooking(@Body Booking booking);

    @PUT("bookings/reject")
    Call<Void> rejectBooking(@Body Booking booking);

    // --- PAYMENTS API ---
    @GET("payments")
    Call<List<Payment>> getAllPayments();

    @POST("payments")
    Call<Payment> createPayment(@Body Payment payment);
}
