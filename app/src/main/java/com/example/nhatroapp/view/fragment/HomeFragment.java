package com.example.nhatroapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.example.nhatroapp.view.RoomAdapter;
import com.example.nhatroapp.view.RoomDetailActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements RoomAdapter.OnRoomClickListener {

    private TextView tvWelcome;
    private ImageView imgHomeBanner;
    private TextView tvBannerTitle, tvBannerSubtitle;
    private View dot1, dot2, dot3;
    private RecyclerView rvHomeRooms;
    private RoomAdapter adapter;
    private final List<Room> roomList = new ArrayList<>();

    private static class BannerItem {
        String imageUrl;
        String title;
        String subtitle;

        BannerItem(String imageUrl, String title, String subtitle) {
            this.imageUrl = imageUrl;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private final BannerItem[] bannerItems = new BannerItem[]{
            new BannerItem(
                    "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267",
                    "ƯU ĐÃI ĐẶT PHÒNG THÁNG NÀY",
                    "Giảm 10% chi phí tháng đầu tiên cho khách đặt trực tuyến"
            ),
            new BannerItem(
                    "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688",
                    "KHÔNG CỌC - GIỜ GIẤC TỰ DO",
                    "Phòng rộng rãi, khóa vân tay 24/7 an ninh tuyệt đối"
            ),
            new BannerItem(
                    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2",
                    "PHÒNG FULL NỘI THẤT",
                    "Máy lạnh Inverter, tủ lạnh 150L, ban công thoáng mát"
            )
    };

    private int currentBannerIndex = 0;
    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private final Runnable bannerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isAdded() && getContext() != null) {
                currentBannerIndex = (currentBannerIndex + 1) % bannerItems.length;
                updateBannerUI(currentBannerIndex);
                bannerHandler.postDelayed(this, 5000);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvWelcome        = view.findViewById(R.id.tvWelcome);
        imgHomeBanner    = view.findViewById(R.id.imgHomeBanner);
        tvBannerTitle    = view.findViewById(R.id.tvBannerTitle);
        tvBannerSubtitle = view.findViewById(R.id.tvBannerSubtitle);
        dot1             = view.findViewById(R.id.dot1);
        dot2             = view.findViewById(R.id.dot2);
        dot3             = view.findViewById(R.id.dot3);
        rvHomeRooms      = view.findViewById(R.id.rvHomeRooms);

        User currentUser = SharedPrefManager.getInstance(requireContext()).getUser();
        if (currentUser != null && currentUser.getFullName() != null) {
            tvWelcome.setText("Xin chào, " + currentUser.getFullName() + "!");
        }

        adapter = new RoomAdapter(roomList, this);
        rvHomeRooms.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHomeRooms.setAdapter(adapter);

        loadRoomsFromSqlServer();
        updateBannerUI(0);

        return view;
    }

    private void updateBannerUI(int index) {
        if (getContext() == null || index < 0 || index >= bannerItems.length) return;

        BannerItem item = bannerItems[index];
        tvBannerTitle.setText(item.title);
        tvBannerSubtitle.setText(item.subtitle);

        Glide.with(this)
                .load(item.imageUrl)
                .centerCrop()
                .into(imgHomeBanner);

        if (dot1 != null && dot2 != null && dot3 != null) {
            dot1.setBackgroundResource(index == 0 ? R.drawable.bg_tag_green : R.drawable.bg_tag_red);
            dot2.setBackgroundResource(index == 1 ? R.drawable.bg_tag_green : R.drawable.bg_tag_red);
            dot3.setBackgroundResource(index == 2 ? R.drawable.bg_tag_green : R.drawable.bg_tag_red);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        bannerHandler.removeCallbacks(bannerRunnable);
        bannerHandler.postDelayed(bannerRunnable, 5000);
        loadRoomsFromSqlServer();
    }

    @Override
    public void onPause() {
        super.onPause();
        bannerHandler.removeCallbacks(bannerRunnable);
    }

    private void loadRoomsFromSqlServer() {
        ApiClient.getApiService().getAllRooms().enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RoomController.getInstance().setRoomList(response.body());
                    roomList.clear();
                    roomList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    useCached();
                }
            }

            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                useCached();
            }
        });
    }

    private void useCached() {
        roomList.clear();
        roomList.addAll(RoomController.getInstance().getRoomList());
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(int position) {
        if (position >= 0 && position < roomList.size()) {
            Room room = roomList.get(position);
            Intent intent = new Intent(requireContext(), RoomDetailActivity.class);
            intent.putExtra("EXTRA_ROOM", room);
            intent.putExtra(RoomDetailActivity.EXTRA_ROOM_ID, room.getId());
            startActivity(intent);
        }
    }
}
