package com.example.movie_ticket_app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.movie_ticket_app.adapters.SeatAdapter;
import com.example.movie_ticket_app.models.Ticket;
import com.example.movie_ticket_app.services.NotificationReceiver;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class SeatSelectionActivity extends AppCompatActivity {

    private String showtimeId, movieTitle, moviePoster, showtimeTime;
    private double price;
    private RecyclerView rvSeats;
    private SeatAdapter seatAdapter;
    private List<String> allSeats;
    private List<String> occupiedSeats;
    private TextView tvInfo, tvTotal;
    private Button btnBook;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        showtimeId = getIntent().getStringExtra("showtimeId");
        price = getIntent().getDoubleExtra("price", 0);
        movieTitle = getIntent().getStringExtra("movieTitle");
        moviePoster = getIntent().getStringExtra("moviePoster");
        showtimeTime = getIntent().getStringExtra("showtimeTime");

        Toolbar toolbar = findViewById(R.id.toolbarSeat);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chọn ghế ngồi");
        }

        db = FirebaseFirestore.getInstance();
        rvSeats = findViewById(R.id.rvSeats);
        tvInfo = findViewById(R.id.tvSelectedSeatsInfo);
        tvTotal = findViewById(R.id.tvTotalPrice);
        btnBook = findViewById(R.id.btnConfirmBooking);

        setupSeats();
        fetchOccupiedSeats();

        btnBook.setOnClickListener(v -> bookTickets());
    }

    private void setupSeats() {
        allSeats = new ArrayList<>();
        String[] rows = {"A", "B", "C", "D", "E", "F"};
        for (String row : rows) {
            for (int i = 1; i <= 8; i++) {
                allSeats.add(row + i);
            }
        }

        occupiedSeats = new ArrayList<>();
        seatAdapter = new SeatAdapter(allSeats, occupiedSeats, selectedSeats -> {
            if (selectedSeats.isEmpty()) {
                tvInfo.setText("Chưa chọn ghế");
                tvTotal.setText("Tổng tiền: 0 VNĐ");
            } else {
                tvInfo.setText("Ghế đã chọn: " + String.join(", ", selectedSeats));
                tvTotal.setText("Tổng tiền: " + String.format("%.0f", selectedSeats.size() * price) + " VNĐ");
            }
        });

        rvSeats.setLayoutManager(new GridLayoutManager(this, 8));
        rvSeats.setAdapter(seatAdapter);
    }

    private void fetchOccupiedSeats() {
        db.collection("tickets")
                .whereEqualTo("showtimeId", showtimeId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    occupiedSeats.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        occupiedSeats.add(doc.getString("seatNumber"));
                    }
                    seatAdapter.notifyDataSetChanged();
                });
    }

    private void bookTickets() {
        List<String> selected = seatAdapter.getSelectedSeats();
        if (selected.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất 1 ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt vé", Toast.LENGTH_SHORT).show();
            return;
        }

        WriteBatch batch = db.batch();
        for (String seat : selected) {
            String ticketId = UUID.randomUUID().toString();
            Ticket ticket = new Ticket(
                ticketId, 
                userId, 
                showtimeId, 
                movieTitle, 
                moviePoster, 
                showtimeTime, 
                seat, 
                price, 
                System.currentTimeMillis()
            );
            batch.set(db.collection("tickets").document(ticketId), ticket);
        }

        btnBook.setEnabled(false);
        batch.commit().addOnSuccessListener(aVoid -> {
            scheduleNotification();
            Toast.makeText(this, "Đặt vé thành công! Bạn sẽ nhận được thông báo nhắc trước giờ chiếu.", Toast.LENGTH_LONG).show();
            finish();
        }).addOnFailureListener(e -> {
            btnBook.setEnabled(true);
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void scheduleNotification() {
        // Phân tích showtimeTime (Ví dụ: "18:30" hoặc "2023-12-25 18:30")
        // Ở đây giả định định dạng là "HH:mm" cho cùng ngày hoặc cần logic phức tạp hơn cho ngày cụ thể
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        try {
            Date date = sdf.parse(showtimeTime);
            if (date != null) {
                Calendar calendar = Calendar.getInstance();
                Calendar showTime = Calendar.getInstance();
                showTime.setTime(date);
                
                // Thiết lập giờ chiếu cho ngày hiện tại
                calendar.set(Calendar.HOUR_OF_DAY, showTime.get(Calendar.HOUR_OF_DAY));
                calendar.set(Calendar.MINUTE, showTime.get(Calendar.MINUTE));
                calendar.set(Calendar.SECOND, 0);

                // Nếu giờ chiếu đã qua trong ngày hôm nay, giả định là cho ngày mai (hoặc xử lý theo date thực tế)
                if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1);
                }

                // Nhắc trước 30 phút
                long reminderTime = calendar.getTimeInMillis() - (30 * 60 * 1000);

                // Nếu thời gian nhắc vẫn lớn hơn hiện tại thì mới lên lịch
                if (reminderTime > System.currentTimeMillis()) {
                    Intent intent = new Intent(this, NotificationReceiver.class);
                    intent.putExtra("movieTitle", movieTitle);
                    intent.putExtra("showtimeTime", showtimeTime);
                    
                    PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this, 
                        (int) System.currentTimeMillis(), 
                        intent, 
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );

                    AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                    if (alarmManager != null) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTime, pendingIntent);
                    }
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
