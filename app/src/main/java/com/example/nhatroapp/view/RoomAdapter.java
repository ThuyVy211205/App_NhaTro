package com.example.nhatroapp.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatroapp.R;
import com.example.nhatroapp.model.Room;

import java.util.List;

/**
 * VIEW – Adapter cho RecyclerView danh sách phòng trọ
 * Áp dụng ViewHolder pattern.
 * Mỗi item có màu sắc theo trạng thái:
 *   Xanh lá = Còn trống
 *   Đỏ      = Đã thuê
 */
public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    // ── Interface callback ──
    public interface OnRoomClickListener {
        void onItemClick(int position);      // Click đơn → Edit
        void onItemLongClick(int position);  // Nhấn giữ → Delete
    }

    private final List<Room> roomList;
    private final OnRoomClickListener listener;

    public RoomAdapter(List<Room> roomList, OnRoomClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    // ── ViewHolder ──
    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvMaPhong;
        TextView tvTenPhong;
        TextView tvGiaThue;
        TextView tvTinhTrang;
        TextView tvNguoiThue;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView    = itemView.findViewById(R.id.cardView);
            tvMaPhong   = itemView.findViewById(R.id.tvMaPhong);
            tvTenPhong  = itemView.findViewById(R.id.tvTenPhong);
            tvGiaThue   = itemView.findViewById(R.id.tvGiaThue);
            tvTinhTrang = itemView.findViewById(R.id.tvTinhTrang);
            tvNguoiThue = itemView.findViewById(R.id.tvNguoiThue);
        }
    }

    // ── Inflate layout item ──
    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    // ── Bind dữ liệu vào ViewHolder ──
    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.tvMaPhong.setText(room.getMaPhong());
        holder.tvTenPhong.setText(room.getTenPhong());
        holder.tvGiaThue.setText(room.getGiaThueChuoiDep() + " / tháng");
        holder.tvTinhTrang.setText(room.getTinhTrangText());

        if (room.isOccupied()) {
            // Đã thuê → màu đỏ
            holder.tvTinhTrang.setTextColor(Color.parseColor("#C62828"));
            holder.tvTinhTrang.setBackgroundResource(R.drawable.bg_tag_red);
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            // Hiển thị tên người thuê
            holder.tvNguoiThue.setVisibility(View.VISIBLE);
            holder.tvNguoiThue.setText("👤 " + room.getTenNguoiThue()
                    + "   📞 " + room.getSoDienThoai());
        } else {
            // Còn trống → màu xanh
            holder.tvTinhTrang.setTextColor(Color.parseColor("#2E7D32"));
            holder.tvTinhTrang.setBackgroundResource(R.drawable.bg_tag_green);
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.tvNguoiThue.setVisibility(View.GONE);
        }

        // Click đơn → mở màn hình sửa
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) listener.onItemClick(pos);
        });

        // Nhấn giữ → hiện dialog xóa
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) listener.onItemLongClick(pos);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }
}
