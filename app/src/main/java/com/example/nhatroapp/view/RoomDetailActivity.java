package com.example.nhatroapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.model.Tenant;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * VIEW – Màn hình Chi Tiết Phòng (RoomDetailActivity)
 * Phân quyền nút: [ ĐẶT PHÒNG NGAY ] ➔ Chuyển sang PaymentActivity (Thanh toán cọc) cho Khách Hàng | [ QUẢN LÝ PHÒNG ] cho Admin.
 */
public class RoomDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ROOM_ID = "EXTRA_ROOM_ID";
    public static final int REQUEST_MANAGE_ROOM = 200;

    private ImageView imgRoom;
    private TextView tvStatusBadge, tvRoomName, tvRoomCode, tvPrice, tvDescription;
    private CardView cardTenantInfo;
    private TextView tvTenantName, tvTenantPhone, tvTenantCCCD, tvTenantAddress;
    private Button btnAction;

    private int roomId = -1;
    private Room currentRoom = null;
    private User currentUser = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_detail);

        currentUser = SharedPrefManager.getInstance(this).getUser();

        initViews();

        if (getIntent().hasExtra("EXTRA_ROOM")) {
            currentRoom = (Room) getIntent().getSerializableExtra("EXTRA_ROOM");
        }

        roomId = getIntent().getIntExtra(EXTRA_ROOM_ID, -1);
        if (currentRoom == null && roomId != -1) {
            currentRoom = RoomController.getInstance().getRoomById(roomId);
        }

        if (currentRoom != null) {
            displayRoomData(currentRoom);
        } else if (roomId == -1) {
            finish();
            return;
        }

        setupActionButton();

        if (roomId != -1) {
            fetchRoomDetailFromApi(roomId);
        }
    }

    private void setupActionButton() {
        if (currentUser != null && currentUser.isAdmin()) {
            btnAction.setText("⚙️ QUẢN LÝ PHÒNG");
            btnAction.setOnClickListener(v -> {
                if (currentRoom != null) {
                    Intent intent = new Intent(RoomDetailActivity.this, AddEditRoomActivity.class);
                    intent.putExtra("EXTRA_ROOM", currentRoom);
                    startActivityForResult(intent, REQUEST_MANAGE_ROOM);
                }
            });
        } else {
            btnAction.setText("🛌 ĐẶT PHÒNG NGAY");
            btnAction.setOnClickListener(v -> {
                if (currentRoom != null) {
                    if (!currentRoom.isAvailable()) {
                        Snackbar.make(findViewById(android.R.id.content), "Phòng này hiện đã được đặt trước đó!", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent(RoomDetailActivity.this, PaymentActivity.class);
                    intent.putExtra("EXTRA_ROOM", currentRoom);
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_MANAGE_ROOM && resultCode == RESULT_OK && data != null) {
            boolean isDeleted = data.getBooleanExtra("EXTRA_DELETED", false);

            if (data.hasExtra("EXTRA_SUCCESS_MESSAGE")) {
                String msg = data.getStringExtra("EXTRA_SUCCESS_MESSAGE");
                if (msg != null && !msg.isEmpty()) {
                    Snackbar.make(findViewById(android.R.id.content), msg, Snackbar.LENGTH_LONG).show();
                }
            }

            if (isDeleted) {
                finish();
            } else {
                if (roomId != -1) {
                    currentRoom = RoomController.getInstance().getRoomById(roomId);
                    if (currentRoom != null) {
                        displayRoomData(currentRoom);
                    }
                }
            }
        }
    }

    private void initViews() {
        imgRoom         = findViewById(R.id.imgRoom);
        tvStatusBadge   = findViewById(R.id.tvStatusBadge);
        tvRoomName      = findViewById(R.id.tvRoomName);
        tvRoomCode      = findViewById(R.id.tvRoomCode);
        tvPrice         = findViewById(R.id.tvPrice);
        tvDescription   = findViewById(R.id.tvDescription);
        cardTenantInfo  = findViewById(R.id.cardTenantInfo);
        tvTenantName    = findViewById(R.id.tvTenantName);
        tvTenantPhone   = findViewById(R.id.tvTenantPhone);
        tvTenantCCCD    = findViewById(R.id.tvTenantCCCD);
        tvTenantAddress = findViewById(R.id.tvTenantAddress);
        btnAction       = findViewById(R.id.btnManageRoom);
    }

    private void fetchRoomDetailFromApi(int id) {
        ApiClient.getApiService().getRoomById(id).enqueue(new Callback<Room>() {
            @Override
            public void onResponse(Call<Room> call, Response<Room> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentRoom = response.body();
                    displayRoomData(currentRoom);
                }
            }

            @Override
            public void onFailure(Call<Room> call, Throwable t) {
                // Keep displayed fallback data
            }
        });
    }

    private void displayRoomData(Room room) {
        if (room == null) return;

        tvRoomName.setText(room.getRoomName());
        tvRoomCode.setText("Mã phòng: " + room.getRoomCode());
        tvPrice.setText(room.getGiaThueChuoiDep() + " / tháng");

        if (room.getDescription() != null && !room.getDescription().trim().isEmpty()) {
            tvDescription.setText(room.getDescription());
        } else {
            tvDescription.setText("Phòng tầng trệt, máy lạnh inverter, WC riêng sạch sẽ, trang bị sẵn tủ quần áo gỗ, kệ bếp mini. Điện 3.5k/kWh, nước 100k/người. Cửa sổ thoáng mát, an ninh 24/7.");
        }

        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
            Glide.with(this).load(room.getImageUrl()).into(imgRoom);
        }

        cardTenantInfo.setVisibility(View.VISIBLE);

        if (room.isAvailable()) {
            tvStatusBadge.setText("Còn trống");
            tvStatusBadge.setBackgroundResource(R.drawable.bg_tag_green);

            tvTenantName.setText("👤 Họ và tên: (Chưa có người đặt)");
            tvTenantPhone.setText("📞 Số điện thoại: Trống");
            tvTenantCCCD.setText("🪪 Trạng thái: Phòng hiện đang còn trống");
            if (tvTenantAddress != null) {
                tvTenantAddress.setText("🏠 Ghi chú: Có thể đặt phòng & dọn vào ở ngay");
            }
        } else if (room.isBooked()) {
            tvStatusBadge.setText("Đã đặt");
            tvStatusBadge.setBackgroundResource(R.drawable.bg_spinner);

            Tenant tenant = room.getTenant();
            String name = (tenant != null && tenant.getFullName() != null) ? tenant.getFullName() : "Khách hàng đã cọc phòng";
            String phone = (tenant != null && tenant.getPhone() != null) ? tenant.getPhone() : "09xxxxxxxx";

            tvTenantName.setText("👤 Khách đặt cọc: " + name);
            tvTenantPhone.setText("📞 Số điện thoại: " + phone);
            tvTenantCCCD.setText("🪪 Trạng thái: Đã đặt cọc - Đã gửi thông báo Admin");
            if (tvTenantAddress != null) {
                tvTenantAddress.setText("🏠 Ghi chú: Đã thanh toán tiền cọc 30%");
            }
        } else {
            tvStatusBadge.setText("Đang thuê");
            tvStatusBadge.setBackgroundResource(R.drawable.bg_tag_red);

            Tenant tenant = room.getTenant();
            if (tenant == null) {
                tenant = new Tenant(1, "Nguyễn Văn An", "0912345678", "012345678901", "123 Lê Lợi, Hà Nội", room.getId());
                room.setTenant(tenant);
            }

            tvTenantName.setText("👤 Người thuê: " + tenant.getFullName());
            tvTenantPhone.setText("📞 Số điện thoại: " + tenant.getPhone());
            tvTenantCCCD.setText("🪪 Số CCCD: " + (tenant.getCccd() != null ? tenant.getCccd() : "012345678901"));
            if (tvTenantAddress != null) {
                tvTenantAddress.setText("🏠 Địa chỉ: " + (tenant.getAddress() != null && !tenant.getAddress().isEmpty() ? tenant.getAddress() : "123 Lê Lợi, Hà Nội"));
            }
        }
    }
}
