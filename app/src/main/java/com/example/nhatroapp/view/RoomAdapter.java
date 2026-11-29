package com.example.nhatroapp.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.nhatroapp.R;
import com.example.nhatroapp.model.Room;

import java.util.List;

/**
 * VIEW – Adapter cho RecyclerView danh sách phòng trọ
 * 3 Trạng thái chuẩn: 🟢 Còn trống | 🟠 Đã đặt | 🔴 Đang thuê.
 * Chỉ hiển thị: Ảnh - Mã phòng - Tên phòng - Giá - Trạng thái.
 */
public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomClickListener {
        void onItemClick(int position);
    }

    private final List<Room> roomList;
    private final OnRoomClickListener listener;

    public RoomAdapter(List<Room> roomList, OnRoomClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView imgRoom;
        TextView tvMaPhong;
        TextView tvTenPhong;
        TextView tvGiaThue;
        TextView tvTinhTrang;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView    = itemView.findViewById(R.id.cardView);
            imgRoom     = itemView.findViewById(R.id.imgRoom);
            tvMaPhong   = itemView.findViewById(R.id.tvMaPhong);
            tvTenPhong  = itemView.findViewById(R.id.tvTenPhong);
            tvGiaThue   = itemView.findViewById(R.id.tvGiaThue);
            tvTinhTrang = itemView.findViewById(R.id.tvTinhTrang);
        }
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.tvMaPhong.setText(room.getRoomCode());
        holder.tvTenPhong.setText(room.getRoomName());
        holder.tvGiaThue.setText(room.getGiaThueChuoiDep() + " / tháng");

        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty() && holder.imgRoom != null) {
            Glide.with(holder.itemView.getContext())
                    .load(room.getImageUrl())
                    .into(holder.imgRoom);
        }

        if (room.isAvailable()) {
            holder.tvTinhTrang.setText("Còn trống");
            holder.tvTinhTrang.setTextColor(Color.parseColor("#2E7D32"));
            holder.tvTinhTrang.setBackgroundResource(R.drawable.bg_tag_green);
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
        } else if (room.isBooked()) {
            holder.tvTinhTrang.setText("Đã đặt");
            holder.tvTinhTrang.setTextColor(Color.parseColor("#E65100"));
            holder.tvTinhTrang.setBackgroundResource(R.drawable.bg_spinner);
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFF3E0"));
        } else {
            holder.tvTinhTrang.setText("Đang thuê");
            holder.tvTinhTrang.setTextColor(Color.parseColor("#C62828"));
            holder.tvTinhTrang.setBackgroundResource(R.drawable.bg_tag_red);
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) {
                listener.onItemClick(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }
}
