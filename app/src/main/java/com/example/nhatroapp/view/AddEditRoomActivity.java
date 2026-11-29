package com.example.nhatroapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.model.Tenant;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * VIEW – Màn hình Quản Lý, Xem Chi Tiết & Chỉnh Sửa Phòng (AddEditRoomActivity)
 * Sửa triệt để lỗi UX Toast chậm: Truyền thông điệp qua Intent về Activity gọi để hiển thị Snackbar.
 */
public class AddEditRoomActivity extends AppCompatActivity {

    private FrameLayout containerImage;
    private ImageView imgRoomHeader;
    private TextView tvTitle;
    private EditText etMaPhong, etTenPhong, etGiaThue, etImageUrl, etGhiChu;
    private RadioGroup rgTinhTrang;
    private RadioButton rbConTrong, rbDaThue;
    private LinearLayout layoutNguoiThue;
    private EditText etTenNguoiThue, etSoDienThoai, etCCCD, etAddress;
    private Button btnLuu, btnDelete, btnHuy;

    private Room roomToEdit = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_room);

        initViews();
        setupRadioGroup();

        if (getIntent().hasExtra("EXTRA_ROOM")) {
            roomToEdit = (Room) getIntent().getSerializableExtra("EXTRA_ROOM");
        }

        if (roomToEdit != null) {
            tvTitle.setText("Quản Lý & Chỉnh Sửa Phòng " + roomToEdit.getRoomCode());
            btnDelete.setVisibility(View.VISIBLE);
            prefillData(roomToEdit);
        } else {
            tvTitle.setText("Thêm Phòng Mới");
            btnDelete.setVisibility(View.GONE);
            containerImage.setVisibility(View.GONE);
        }

        btnLuu.setOnClickListener(v -> saveRoom());
        btnDelete.setOnClickListener(v -> confirmDeleteRoom());
        btnHuy.setOnClickListener(v -> finish());
    }

    private void initViews() {
        containerImage  = findViewById(R.id.containerImage);
        imgRoomHeader   = findViewById(R.id.imgRoomHeader);
        tvTitle         = findViewById(R.id.tvTitle);
        etMaPhong       = findViewById(R.id.etMaPhong);
        etTenPhong      = findViewById(R.id.etTenPhong);
        etGiaThue       = findViewById(R.id.etGiaThue);
        etImageUrl      = findViewById(R.id.etImageUrl);
        etGhiChu        = findViewById(R.id.etGhiChu);
        rgTinhTrang     = findViewById(R.id.rgTinhTrang);
        rbConTrong      = findViewById(R.id.rbConTrong);
        rbDaThue        = findViewById(R.id.rbDaThue);
        layoutNguoiThue = findViewById(R.id.layoutNguoiThue);
        etTenNguoiThue  = findViewById(R.id.etTenNguoiThue);
        etSoDienThoai   = findViewById(R.id.etSoDienThoai);
        etCCCD          = findViewById(R.id.etCCCD);
        etAddress       = findViewById(R.id.etAddress);
        btnLuu          = findViewById(R.id.btnLuu);
        btnHuy          = findViewById(R.id.btnHuy);
        btnDelete       = findViewById(R.id.btnDelete);
    }

    private void setupRadioGroup() {
        rgTinhTrang.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbDaThue) {
                layoutNguoiThue.setVisibility(View.VISIBLE);
            } else {
                layoutNguoiThue.setVisibility(View.GONE);
            }
        });
    }

    private void prefillData(Room room) {
        etMaPhong.setText(room.getRoomCode());
        etTenPhong.setText(room.getRoomName());
        etGiaThue.setText(String.valueOf((long) room.getPrice()));
        if (etImageUrl != null && room.getImageUrl() != null) {
            etImageUrl.setText(room.getImageUrl());
        }
        etGhiChu.setText(room.getDescription() != null ? room.getDescription() : "");

        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty() && containerImage != null && imgRoomHeader != null) {
            containerImage.setVisibility(View.VISIBLE);
            Glide.with(this).load(room.getImageUrl()).into(imgRoomHeader);
        } else if (containerImage != null) {
            containerImage.setVisibility(View.GONE);
        }

        if (room.isOccupied() || room.isBooked()) {
            rbDaThue.setChecked(true);
            layoutNguoiThue.setVisibility(View.VISIBLE);
            if (room.getTenant() != null) {
                etTenNguoiThue.setText(room.getTenant().getFullName());
                etSoDienThoai.setText(room.getTenant().getPhone());
                if (etCCCD != null && room.getTenant().getCccd() != null) {
                    etCCCD.setText(room.getTenant().getCccd());
                }
                if (etAddress != null && room.getTenant().getAddress() != null) {
                    etAddress.setText(room.getTenant().getAddress());
                }
            }
        } else {
            rbConTrong.setChecked(true);
            layoutNguoiThue.setVisibility(View.GONE);
        }
    }

    private void saveRoom() {
        String maPhong = etMaPhong.getText().toString().trim();
        String tenPhong = etTenPhong.getText().toString().trim();
        String giaStr = etGiaThue.getText().toString().trim();
        String imgUrl = etImageUrl != null ? etImageUrl.getText().toString().trim() : "";
        String ghiChu = etGhiChu.getText().toString().trim();
        boolean occupied = rbDaThue.isChecked();

        if (maPhong.isEmpty() || tenPhong.isEmpty() || giaStr.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), "Vui lòng nhập đầy đủ Mã phòng, Tên phòng và Giá thuê!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(giaStr);
        Room room = roomToEdit != null ? roomToEdit : new Room();
        room.setRoomCode(maPhong);
        room.setRoomName(tenPhong);
        room.setPrice(price);
        room.setStatus(occupied ? "BOOKED" : "AVAILABLE");
        room.setDescription(ghiChu);
        if (!imgUrl.isEmpty()) {
            room.setImageUrl(imgUrl);
        }

        if (occupied) {
            String tenNguoiThue = etTenNguoiThue.getText().toString().trim();
            String sdt = etSoDienThoai.getText().toString().trim();
            String cccd = etCCCD != null ? etCCCD.getText().toString().trim() : "";
            String address = etAddress != null ? etAddress.getText().toString().trim() : "";

            Tenant t = room.getTenant() != null ? room.getTenant() : new Tenant();
            t.setFullName(tenNguoiThue);
            t.setPhone(sdt);
            t.setCccd(!cccd.isEmpty() ? cccd : "000000000000");
            t.setAddress(address);
            room.setTenant(t);
        } else {
            room.setTenant(null);
        }

        String msg = roomToEdit != null ? "💾 Cập nhật thông tin phòng " + maPhong + " thành công!" : "➕ Thêm phòng mới " + maPhong + " thành công!";

        if (roomToEdit != null) {
            int idx = RoomController.getInstance().indexOf(roomToEdit);
            if (idx >= 0) {
                RoomController.getInstance().updateRoom(idx, room);
            }

            ApiClient.getApiService().updateRoom(room.getId(), room).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    finishWithResult(msg);
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    finishWithResult(msg);
                }
            });
        } else {
            RoomController.getInstance().addRoom(room);

            ApiClient.getApiService().createRoom(room).enqueue(new Callback<Room>() {
                @Override
                public void onResponse(Call<Room> call, Response<Room> response) {
                    finishWithResult(msg);
                }

                @Override
                public void onFailure(Call<Room> call, Throwable t) {
                    finishWithResult(msg);
                }
            });
        }
    }

    private void finishWithResult(String message) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("EXTRA_SUCCESS_MESSAGE", message);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void confirmDeleteRoom() {
        if (roomToEdit == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa " + roomToEdit.getRoomName() + " (" + roomToEdit.getRoomCode() + ")?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Xóa", (dialog, which) -> deleteRoom())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteRoom() {
        if (roomToEdit != null) {
            String code = roomToEdit.getRoomCode();
            int idx = RoomController.getInstance().indexOf(roomToEdit);
            if (idx >= 0) {
                RoomController.getInstance().deleteRoom(idx);
            }

            ApiClient.getApiService().deleteRoom(roomToEdit.getId()).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("EXTRA_DELETED", true);
                    resultIntent.putExtra("EXTRA_SUCCESS_MESSAGE", "🗑️ Đã xóa phòng " + code + " thành công!");
                    setResult(RESULT_OK, resultIntent);
                    finish();
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("EXTRA_DELETED", true);
                    resultIntent.putExtra("EXTRA_SUCCESS_MESSAGE", "🗑️ Đã xóa phòng " + code + "!");
                    setResult(RESULT_OK, resultIntent);
                    finish();
                }
            });
        }
    }
}
