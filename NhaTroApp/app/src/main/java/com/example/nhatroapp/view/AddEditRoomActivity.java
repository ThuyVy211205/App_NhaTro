package com.example.nhatroapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nhatroapp.R;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Room;

/**
 * VIEW – Màn hình Thêm / Sửa phòng trọ
 *
 * Chế độ THÊM: không có extra "index" → tạo phòng mới
 * Chế độ SỬA:  có extra "index"       → điền sẵn thông tin, lưu lại
 *
 * Validate:
 *  - Mã phòng, tên phòng, giá thuê không được rỗng
 *  - Giá thuê phải là số dương
 *  - Mã phòng không được trùng
 *  - Nếu chọn "Đã thuê" → tên người thuê và SĐT bắt buộc
 */
public class AddEditRoomActivity extends AppCompatActivity {

    // ── UI ──
    private TextView tvTitle;
    private EditText etMaPhong, etTenPhong, etGiaThue, etGhiChu;
    private RadioGroup rgTinhTrang;
    private RadioButton rbConTrong, rbDaThue;
    private LinearLayout layoutNguoiThue;
    private EditText etTenNguoiThue, etSoDienThoai;
    private Button btnLuu, btnHuy;

    // ── Controller ──
    private RoomController controller;
    private int editIndex = -1; // -1 = chế độ thêm mới

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_room);

        controller = RoomController.getInstance();

        initViews();
        setupRadioGroup();

        // Xác định chế độ: thêm hay sửa
        editIndex = getIntent().getIntExtra(MainActivity.KEY_INDEX, -1);
        if (editIndex >= 0) {
            // Chế độ SỬA: điền sẵn dữ liệu
            tvTitle.setText("Sửa phòng trọ");
            prefillData(controller.getRoomAt(editIndex));
        } else {
            // Chế độ THÊM
            tvTitle.setText("Thêm phòng mới");
        }

        btnLuu.setOnClickListener(v -> saveRoom());
        btnHuy.setOnClickListener(v -> finish());
    }

    private void initViews() {
        tvTitle         = findViewById(R.id.tvTitle);
        etMaPhong       = findViewById(R.id.etMaPhong);
        etTenPhong      = findViewById(R.id.etTenPhong);
        etGiaThue       = findViewById(R.id.etGiaThue);
        etGhiChu        = findViewById(R.id.etGhiChu);
        rgTinhTrang     = findViewById(R.id.rgTinhTrang);
        rbConTrong      = findViewById(R.id.rbConTrong);
        rbDaThue        = findViewById(R.id.rbDaThue);
        layoutNguoiThue = findViewById(R.id.layoutNguoiThue);
        etTenNguoiThue  = findViewById(R.id.etTenNguoiThue);
        etSoDienThoai   = findViewById(R.id.etSoDienThoai);
        btnLuu          = findViewById(R.id.btnLuu);
        btnHuy          = findViewById(R.id.btnHuy);
    }

    /** Hiện/ẩn phần thông tin người thuê theo trạng thái chọn */
    private void setupRadioGroup() {
        rgTinhTrang.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbDaThue) {
                layoutNguoiThue.setVisibility(View.VISIBLE);
            } else {
                layoutNguoiThue.setVisibility(View.GONE);
                etTenNguoiThue.setText("");
                etSoDienThoai.setText("");
            }
        });
    }

    /** Điền sẵn dữ liệu khi ở chế độ SỬA */
    private void prefillData(Room room) {
        etMaPhong.setText(room.getMaPhong());
        etTenPhong.setText(room.getTenPhong());
        etGiaThue.setText(String.valueOf((long) room.getGiaThue()));
        etGhiChu.setText(room.getGhiChu());

        if (room.isOccupied()) {
            rbDaThue.setChecked(true); // listener sẽ hiện layoutNguoiThue
            etTenNguoiThue.setText(room.getTenNguoiThue());
            etSoDienThoai.setText(room.getSoDienThoai());
            layoutNguoiThue.setVisibility(View.VISIBLE);
        } else {
            rbConTrong.setChecked(true);
        }
    }

    /** Lưu phòng sau khi validate */
    private void saveRoom() {
        // ── Đọc dữ liệu từ form ──
        String maPhong      = etMaPhong.getText().toString().trim();
        String tenPhong     = etTenPhong.getText().toString().trim();
        String giaStr       = etGiaThue.getText().toString().trim();
        String ghiChu       = etGhiChu.getText().toString().trim();
        boolean occupied    = rbDaThue.isChecked();
        String tenNguoiThue = etTenNguoiThue.getText().toString().trim();
        String soDienThoai  = etSoDienThoai.getText().toString().trim();

        // ── Validate ──
        if (maPhong.isEmpty()) {
            etMaPhong.setError("Vui lòng nhập mã phòng");
            etMaPhong.requestFocus();
            return;
        }
        if (tenPhong.isEmpty()) {
            etTenPhong.setError("Vui lòng nhập tên phòng");
            etTenPhong.requestFocus();
            return;
        }
        if (giaStr.isEmpty()) {
            etGiaThue.setError("Vui lòng nhập giá thuê");
            etGiaThue.requestFocus();
            return;
        }
        double giaThue;
        try {
            giaThue = Double.parseDouble(giaStr);
            if (giaThue <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etGiaThue.setError("Giá thuê phải là số dương");
            etGiaThue.requestFocus();
            return;
        }
        if (occupied && tenNguoiThue.isEmpty()) {
            etTenNguoiThue.setError("Vui lòng nhập tên người thuê");
            etTenNguoiThue.requestFocus();
            return;
        }
        if (occupied && soDienThoai.isEmpty()) {
            etSoDienThoai.setError("Vui lòng nhập số điện thoại");
            etSoDienThoai.requestFocus();
            return;
        }
        if (occupied && !soDienThoai.matches("0\\d{9,10}")) {
            etSoDienThoai.setError("Số điện thoại không hợp lệ (VD: 0912345678)");
            etSoDienThoai.requestFocus();
            return;
        }
        // Kiểm tra mã phòng trùng
        if (controller.isMaPhongExist(maPhong, editIndex)) {
            etMaPhong.setError("Mã phòng đã tồn tại");
            etMaPhong.requestFocus();
            return;
        }

        // ── Tạo đối tượng Room ──
        Room room = new Room(maPhong, tenPhong, giaThue, occupied,
                occupied ? tenNguoiThue : "",
                occupied ? soDienThoai : "",
                ghiChu);

        // ── Gọi Controller để lưu ──
        if (editIndex >= 0) {
            controller.updateRoom(editIndex, room);
            Toast.makeText(this, "Đã cập nhật phòng " + tenPhong, Toast.LENGTH_SHORT).show();
        } else {
            controller.addRoom(room);
            Toast.makeText(this, "Đã thêm phòng " + tenPhong, Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
        finish();
    }
}
