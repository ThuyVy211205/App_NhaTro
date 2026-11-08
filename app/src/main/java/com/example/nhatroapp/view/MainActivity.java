package com.example.nhatroapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatroapp.R;
import com.example.nhatroapp.controller.RoomController;
import com.example.nhatroapp.model.Room;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * VIEW – Màn hình chính
 * Hiển thị danh sách phòng trọ bằng RecyclerView.
 * Chức năng:
 *  - Xem danh sách phòng (Read)
 *  - Nhấn FAB (+) → Thêm phòng mới (Create)
 *  - Click item   → Sửa phòng (Update)
 *  - Nhấn giữ item → Xóa phòng (Delete)
 *  - [Nâng cao] Tìm kiếm + Lọc theo trạng thái
 *  - [Nâng cao] Thống kê số phòng
 */
public class MainActivity extends AppCompatActivity
        implements RoomAdapter.OnRoomClickListener {

    // ── UI Components ──
    private RecyclerView recyclerView;
    private RoomAdapter adapter;
    private TextView tvEmptyState;

    // Nâng cao: thống kê
    private TextView tvTongPhong, tvConTrong, tvDaThue, tvDoanhThu;
    // Nâng cao: tìm kiếm & lọc
    private EditText etSearch;
    private Spinner spFilter;

    private FloatingActionButton fabAdd;

    // ── Dữ liệu ──
    private RoomController controller;
    private final List<Room> displayList = new ArrayList<>();

    public static final int REQUEST_ADD  = 100;
    public static final int REQUEST_EDIT = 101;
    public static final String KEY_INDEX = "index";

    // ── Lifecycle ──
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        controller = RoomController.getInstance();

        initViews();
        setupRecyclerView();
        setupSearchAndFilter();
        setupFab();

        refreshAll();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            // Làm mới danh sách sau khi thêm / sửa
            refreshAll();
        }
    }

    // ── Khởi tạo View ──
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvTongPhong  = findViewById(R.id.tvTongPhong);
        tvConTrong   = findViewById(R.id.tvConTrong);
        tvDaThue     = findViewById(R.id.tvDaThue);
        tvDoanhThu   = findViewById(R.id.tvDoanhThu);
        etSearch     = findViewById(R.id.etSearch);
        spFilter     = findViewById(R.id.spFilter);
        fabAdd       = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        adapter = new RoomAdapter(displayList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupFab() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditRoomActivity.class);
            startActivityForResult(intent, REQUEST_ADD);
        });
    }

    // ── Tìm kiếm & Lọc (Nâng cao) ──
    private void setupSearchAndFilter() {
        // Ô tìm kiếm: lọc realtime theo từ khóa
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Spinner: lọc theo trạng thái
        String[] filterOptions = {"Tất cả", "Còn trống", "Đã thuê"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, filterOptions);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilter.setAdapter(spinnerAdapter);
        spFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                applyFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // ── Logic lọc & hiển thị ──
    private void applyFilter() {
        String keyword = etSearch.getText().toString();
        int filterPos  = spFilter.getSelectedItemPosition();

        List<Room> filtered = controller.searchAndFilter(keyword, filterPos);

        displayList.clear();
        displayList.addAll(filtered);
        adapter.notifyDataSetChanged();

        // Hiện thông báo nếu danh sách rỗng
        if (displayList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void updateStats() {
        int total       = controller.getRoomList().size();
        int empty       = controller.countEmpty();
        int rented      = controller.countOccupied();
        double doanhthu = controller.tongDoanhThu();

        tvTongPhong.setText("Tổng: " + total);
        tvConTrong.setText("Trống: " + empty);
        tvDaThue.setText("Đã thuê: " + rented);
        tvDoanhThu.setText(String.format(Locale.US, "Thu: %,.0f đ", doanhthu));
    }

    private void refreshAll() {
        applyFilter();
        updateStats();
    }

    // ── Callback từ RoomAdapter ──

    /** Click đơn → mở AddEditRoomActivity ở chế độ SỬA */
    @Override
    public void onItemClick(int position) {
        Room room = displayList.get(position);
        int realIndex = controller.indexOf(room);

        Intent intent = new Intent(this, AddEditRoomActivity.class);
        intent.putExtra(KEY_INDEX, realIndex);
        startActivityForResult(intent, REQUEST_EDIT);
    }

    /** Nhấn giữ → hiện AlertDialog xác nhận XÓA */
    @Override
    public void onItemLongClick(int position) {
        Room room = displayList.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa phòng \"" + room.getTenPhong() + "\" không?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int realIndex = controller.indexOf(room);
                    controller.deleteRoom(realIndex);
                    Toast.makeText(this,
                            "Đã xóa " + room.getTenPhong(), Toast.LENGTH_SHORT).show();
                    refreshAll();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
