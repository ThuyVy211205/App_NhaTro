package com.example.nhatroapp.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nhatroapp.R;
import com.example.nhatroapp.controller.RoomController;

import java.util.Locale;

public class RevenueFragment extends Fragment {

    private TextView tvTodayRevenue, tvMonthRevenue, tvYearRevenue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_revenue, container, false);

        tvTodayRevenue = view.findViewById(R.id.tvTodayRevenue);
        tvMonthRevenue = view.findViewById(R.id.tvMonthRevenue);
        tvYearRevenue = view.findViewById(R.id.tvYearRevenue);

        updateRevenue();

        return view;
    }

    private void updateRevenue() {
        double total = RoomController.getInstance().tongDoanhThu();
        tvTodayRevenue.setText(String.format(Locale.US, "%,.0f đ", total * 0.4));
        tvMonthRevenue.setText(String.format(Locale.US, "%,.0f đ", total));
        tvYearRevenue.setText(String.format(Locale.US, "%,.0f đ", total * 12));
    }
}
