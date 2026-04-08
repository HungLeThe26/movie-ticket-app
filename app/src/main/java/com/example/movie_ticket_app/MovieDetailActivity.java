package com.example.movie_ticket_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.movie_ticket_app.adapters.ShowtimeAdapter;
import com.example.movie_ticket_app.models.Movie;
import com.example.movie_ticket_app.models.Showtime;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView ivPoster;
    private TextView tvTitle, tvGenre, tvDescription;
    private RecyclerView rvShowtimes;
    private ShowtimeAdapter showtimeAdapter;
    private List<Showtime> showtimeList;
    private FirebaseFirestore db;
    private Movie movie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết phim");
        }

        db = FirebaseFirestore.getInstance();
        movie = (Movie) getIntent().getSerializableExtra("movie");

        ivPoster = findViewById(R.id.ivDetailPoster);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvGenre = findViewById(R.id.tvDetailGenre);
        tvDescription = findViewById(R.id.tvDetailDescription);
        rvShowtimes = findViewById(R.id.rvShowtimes);

        if (movie != null) {
            tvTitle.setText(movie.getTitle());
            tvGenre.setText(movie.getGenre());
            tvDescription.setText(movie.getDescription());
            Glide.with(this).load(movie.getPosterUrl()).into(ivPoster);
        }

        showtimeList = new ArrayList<>();
        showtimeAdapter = new ShowtimeAdapter(showtimeList, showtime -> {
            Intent intent = new Intent(MovieDetailActivity.this, SeatSelectionActivity.class);
            intent.putExtra("showtimeId", showtime.getId());
            intent.putExtra("price", showtime.getPrice());
            intent.putExtra("movieTitle", movie.getTitle());
            intent.putExtra("moviePoster", movie.getPosterUrl());
            intent.putExtra("showtimeTime", showtime.getTime());
            startActivity(intent);
        });
        
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        rvShowtimes.setAdapter(showtimeAdapter);

        fetchShowtimes();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void fetchShowtimes() {
        if (movie == null) return;
        db.collection("showtimes")
                .whereEqualTo("movieId", movie.getId())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        showtimeList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Showtime showtime = document.toObject(Showtime.class);
                            showtime.setId(document.getId());
                            showtimeList.add(showtime);
                        }
                        showtimeAdapter.notifyDataSetChanged();
                    }
                });
    }
}
