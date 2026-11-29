package com.example.nhatroapp.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.nhatroapp.R;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.repository.BookingRepository;

import java.util.Locale;

public class DashboardFragment extends Fragment {

    private CardView cardAdminNotification, cardTotalRooms, cardAvailableRooms, cardBookedRooms, cardOccupiedRooms;
    private TextView tvAdminNotificationText, tvTotalRooms, tvAvailableRooms, tvBookedRooms, tvOccupiedRooms;
    private TextView tvTodayRevenue, tvMonthRevenue, tvYearRevenue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        cardAdminNotification   = view.findViewById(R.id.cardAdminNotification);
        tvAdminNotificationText = view.findViewById(R.id.tvAdminNotificationText);

        cardTotalRooms     = view.findViewById(R.id.cardTotalRooms);
        cardAvailableRooms = view.findViewById(R.id.cardAvailableRooms);
        cardBookedRooms    = view.findViewById(R.id.cardBookedRooms);
        cardOccupiedRooms  = view.findViewById(R.id.cardOccupiedRooms);

        tvTotalRooms     = view.findViewById(R.id.tvTotalRooms);
        tvAvailableRooms = view.findViewById(R.id.tvAvailableRooms);
        tvBookedRooms    = view.findViewById(R.id.tvBookedRooms);
        tvOccupiedRooms  = view.findViewById(R.id.tvOccupiedRooms);

        tvTodayRevenue   = view.findViewById(R.id.tvTodayRevenue);
        tvMonthRevenue   = view.findViewById(R.id.tvMonthRevenue);
        tvYearRevenue    = view.findViewById(R.id.tvYearRevenue);

        setupCardClickListeners();
        updateDashboardAndRevenue();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboardAndRevenue();
    }

    private void setupCardClickListeners() {
        if (cardAdminNotification != null) {
            cardAdminNotification.setOnClickListener(v -> navigateToFragment(new BookingFragment()));
        }
        cardTotalRooms.setOnClickListener(v -> navigateToRoomFilter(0));
        cardAvailableRooms.setOnClickListener(v -> navigateToRoomFilter(1));
        cardBookedRooms.setOnClickListener(v -> navigateToRoomFilter(2));
        cardOccupiedRooms.setOnClickListener(v -> navigateToRoomFilter(3));
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() != null && fragment != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
        }
    }

    private void navigateToRoomFilter(int filterStatus) {
        RoomFragment fragment = new RoomFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("EXTRA_FILTER_STATUS", filterStatus);
        fragment.setArguments(bundle);

        navigateToFragment(fragment);
    }

    private void updateDashboardAndRevenue() {
        int total = RoomController.getInstance().getRoomList().size();
        int empty = RoomController.getInstance().countEmpty();
        int booked = RoomController.getInstance().countBooked();
        int occupied = RoomController.getInstance().countOccupied();
        double totalRevenue = RoomController.getInstance().tongDoanhThu();

        int pendingBookings = BookingRepository.getInstance().countPendingBookings();
        if (tvAdminNotificationText != null) {
            tvAdminNotificationText.setText("🔔 Có đặt phòng mới (" + pendingBookings + ")");
        }

        // Thống kê phòng
        tvTotalRooms.setText(String.valueOf(total));
        tvAvailableRooms.setText(String.valueOf(empty));
        tvBookedRooms.setText(String.valueOf(booked));
        tvOccupiedRooms.setText(String.valueOf(occupied));

        // Thống kê doanh thu gộp vào Dashboard
        tvTodayRevenue.setText(String.format(Locale.US, "%,.0f đ", totalRevenue * 0.4));
        tvMonthRevenue.setText(String.format(Locale.US, "%,.0f đ", totalRevenue));
        tvYearRevenue.setText(String.format(Locale.US, "%,.0f đ", totalRevenue * 12));
    }
}
