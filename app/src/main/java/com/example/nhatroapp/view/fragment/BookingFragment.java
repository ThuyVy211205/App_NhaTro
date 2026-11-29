package com.example.nhatroapp.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.model.Booking;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.repository.BookingRepository;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.example.nhatroapp.view.adapter.BookingAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingFragment extends Fragment {

    private TextView tvBookingTitle;
    private RecyclerView rvBookings;
    private BookingAdapter adapter;
    private final List<Booking> bookingList = new ArrayList<>();
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking, container, false);

        tvBookingTitle = view.findViewById(R.id.tvBookingTitle);
        rvBookings     = view.findViewById(R.id.rvBookings);

        currentUser = SharedPrefManager.getInstance(requireContext()).getUser();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (isAdmin) {
            tvBookingTitle.setText("ADMIN - QUẢN LÝ ĐƠN ĐẶT PHÒNG");
        } else {
            tvBookingTitle.setText("BOOKING CỦA TÔI");
        }

        adapter = new BookingAdapter(bookingList);
        rvBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBookings.setAdapter(adapter);

        loadBookings();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        bookingList.clear();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (isAdmin) {
            bookingList.addAll(BookingRepository.getInstance().getAllBookings());
        } else {
            int userId = currentUser != null ? currentUser.getId() : 2;
            bookingList.addAll(BookingRepository.getInstance().getBookingsByUserId(userId));
        }

        adapter.notifyDataSetChanged();

        // Fetch API
        ApiClient.getApiService().getAllBookings().enqueue(new Callback<List<Booking>>() {
            @Override
            public void onResponse(Call<List<Booking>> call, Response<List<Booking>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    bookingList.clear();
                    bookingList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Booking>> call, Throwable t) {
                // Keep local shared bookings
            }
        });
    }
}
