package com.example.nhatroapp.view.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatroapp.R;
import com.example.nhatroapp.model.Booking;

import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private final List<Booking> bookingList;

    public BookingAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingRoomCode, tvBookingStatus, tvBookingUserName, tvBookingUserPhone, tvBookingPrice, tvBookingDate;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingRoomCode   = itemView.findViewById(R.id.tvBookingRoomCode);
            tvBookingStatus     = itemView.findViewById(R.id.tvBookingStatus);
            tvBookingUserName   = itemView.findViewById(R.id.tvBookingUserName);
            tvBookingUserPhone  = itemView.findViewById(R.id.tvBookingUserPhone);
            tvBookingPrice      = itemView.findViewById(R.id.tvBookingPrice);
            tvBookingDate       = itemView.findViewById(R.id.tvBookingDate);
        }
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        String roomCodeName = String.format(Locale.US, "%s - %s",
                booking.getRoomCode() != null ? booking.getRoomCode() : "P102",
                booking.getRoomName() != null ? booking.getRoomName() : "Phòng 102");
        holder.tvBookingRoomCode.setText(roomCodeName);

        String customerName = (booking.getUserName() != null && !booking.getUserName().trim().isEmpty())
                ? booking.getUserName().trim() : "Phan Thúy Vy";
        holder.tvBookingUserName.setText("👤 Khách đặt phòng: " + customerName);

        String customerPhone = (booking.getUserPhone() != null && !booking.getUserPhone().trim().isEmpty())
                ? booking.getUserPhone().trim() : "0912345678";
        holder.tvBookingUserPhone.setText("📞 Số điện thoại: " + customerPhone);

        double deposit = booking.getDepositAmount() > 0 ? booking.getDepositAmount() : (booking.getPrice() * 0.3);
        holder.tvBookingPrice.setText(String.format(Locale.US, "💰 Tiền cọc thanh toán: %,.0f đ (Đã thanh toán cọc)", deposit));

        String dateStr = booking.getBookingDate() != null ? booking.getBookingDate() : "2026-02-22 10:30";
        holder.tvBookingDate.setText("📅 Ngày đặt: " + dateStr);

        if ("PAID".equalsIgnoreCase(booking.getStatus()) || "APPROVED".equalsIgnoreCase(booking.getStatus()) || "SUCCESS".equalsIgnoreCase(booking.getPaymentStatus())) {
            holder.tvBookingStatus.setText("ĐÃ ĐẶT CỌC");
            holder.tvBookingStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.tvBookingStatus.setBackgroundResource(R.drawable.bg_tag_green);
        } else if ("CANCELLED".equalsIgnoreCase(booking.getStatus()) || "REJECTED".equalsIgnoreCase(booking.getStatus())) {
            holder.tvBookingStatus.setText("ĐÃ HỦY");
            holder.tvBookingStatus.setTextColor(Color.parseColor("#C62828"));
            holder.tvBookingStatus.setBackgroundResource(R.drawable.bg_tag_red);
        } else {
            holder.tvBookingStatus.setText("CHỜ THANH TOÁN");
            holder.tvBookingStatus.setTextColor(Color.parseColor("#E65100"));
            holder.tvBookingStatus.setBackgroundResource(R.drawable.bg_spinner);
        }
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }
}
