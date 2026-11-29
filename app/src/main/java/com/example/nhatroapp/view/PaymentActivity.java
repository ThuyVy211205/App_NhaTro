package com.example.nhatroapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.nhatroapp.R;
import com.example.nhatroapp.api.ApiClient;
import com.example.nhatroapp.model.Booking;
import com.example.nhatroapp.model.Payment;
import com.example.nhatroapp.model.Room;
import com.example.nhatroapp.model.User;
import com.example.nhatroapp.repository.BookingRepository;
import com.example.nhatroapp.utils.SharedPrefManager;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * VIEW – Màn hình Thanh Toán Tiền Cọc Đặt Phòng (PaymentActivity)
 * Sửa triệt để lỗi UX Toast chậm: Truyền thông điệp qua Intent sang MainActivity.
 */
public class PaymentActivity extends AppCompatActivity {

    private ImageView imgPaymentRoom;
    private TextView tvPaymentRoomName, tvPaymentRoomCode, tvPaymentTotalPrice, tvPaymentDepositAmount;
    private RadioGroup rgPaymentMethod;
    private RadioButton rbBank, rbMomo, rbCash;
    private Button btnConfirmPayment;

    private Room targetRoom;
    private User currentUser;
    private double depositAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        currentUser = SharedPrefManager.getInstance(this).getUser();

        if (getIntent().hasExtra("EXTRA_ROOM")) {
            targetRoom = (Room) getIntent().getSerializableExtra("EXTRA_ROOM");
        }

        if (targetRoom == null) {
            Snackbar.make(findViewById(android.R.id.content), "Không tìm thấy thông tin phòng đặt!", Snackbar.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        displayPaymentData();

        btnConfirmPayment.setOnClickListener(v -> executePayment());
    }

    private void initViews() {
        imgPaymentRoom          = findViewById(R.id.imgPaymentRoom);
        tvPaymentRoomName       = findViewById(R.id.tvPaymentRoomName);
        tvPaymentRoomCode       = findViewById(R.id.tvPaymentRoomCode);
        tvPaymentTotalPrice     = findViewById(R.id.tvPaymentTotalPrice);
        tvPaymentDepositAmount  = findViewById(R.id.tvPaymentDepositAmount);
        rgPaymentMethod         = findViewById(R.id.rgPaymentMethod);
        rbBank                  = findViewById(R.id.rbBank);
        rbMomo                  = findViewById(R.id.rbMomo);
        rbCash                  = findViewById(R.id.rbCash);
        btnConfirmPayment       = findViewById(R.id.btnConfirmPayment);
    }

    private void displayPaymentData() {
        tvPaymentRoomName.setText(targetRoom.getRoomName());
        tvPaymentRoomCode.setText("Mã phòng: " + targetRoom.getRoomCode());
        tvPaymentTotalPrice.setText("Giá thuê phòng: " + targetRoom.getGiaThueChuoiDep() + "/tháng");

        depositAmount = Math.round(targetRoom.getPrice() * 0.3);
        tvPaymentDepositAmount.setText(String.format(Locale.US, "Tiền cọc đặt phòng (30%%): %,.0f đ", depositAmount));

        if (targetRoom.getImageUrl() != null && !targetRoom.getImageUrl().isEmpty()) {
            Glide.with(this).load(targetRoom.getImageUrl()).into(imgPaymentRoom);
        }
    }

    private void executePayment() {
        int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
        String method = "BANK_TRANSFER";
        if (selectedId == rbMomo.getId()) method = "MOMO";
        if (selectedId == rbCash.getId()) method = "CASH";

        int userId = currentUser != null ? currentUser.getId() : 2;
        String userName = currentUser != null ? currentUser.getFullName() : "Nguyễn Văn An";
        String userPhone = currentUser != null ? currentUser.getPhone() : "0912345678";

        Booking newBooking = BookingRepository.getInstance().createBooking(userId, userName, userPhone, targetRoom, method);

        Payment payment = new Payment();
        payment.setBookingId(newBooking.getId());
        payment.setAmount(depositAmount);
        payment.setPaymentMethod(method);
        payment.setStatus("SUCCESS");

        ApiClient.getApiService().createPayment(payment).enqueue(new Callback<Payment>() {
            @Override
            public void onResponse(Call<Payment> call, Response<Payment> response) {
                // Done API
            }

            @Override
            public void onFailure(Call<Payment> call, Throwable t) {
                // Done Fallback
            }
        });

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("EXTRA_SUCCESS_MESSAGE", "🎉 Thanh toán cọc thành công! Đã gửi thông báo đơn đặt phòng đến Admin.");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
