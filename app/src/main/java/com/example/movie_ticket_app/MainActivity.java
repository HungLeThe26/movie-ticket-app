package com.example.movie_ticket_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.movie_ticket_app.adapters.MovieAdapter;
import com.example.movie_ticket_app.adapters.TicketAdapter;
import com.example.movie_ticket_app.models.Movie;
import com.example.movie_ticket_app.models.Showtime;
import com.example.movie_ticket_app.models.Theater;
import com.example.movie_ticket_app.models.Ticket;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private MovieAdapter movieAdapter;
    private TicketAdapter ticketAdapter;
    private List<Movie> movieList;
    private List<Ticket> ticketList;
    private Map<String, String> movieTitles = new HashMap<>();
    private Map<String, String> showtimeTimes = new HashMap<>();
    
    private RecyclerView rvMovies, rvMyTickets;
    private TabLayout tabLayout;
    
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            navigateToLogin();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Movie Ticket App");
        }

        db = FirebaseFirestore.getInstance();
        
        rvMovies = findViewById(R.id.rvMovies);
        rvMyTickets = findViewById(R.id.rvMyTickets);
        tabLayout = findViewById(R.id.tabLayout);

        // Setup Movies
        movieList = new ArrayList<>();
        movieAdapter = new MovieAdapter(movieList, movie -> {
            Intent intent = new Intent(MainActivity.this, MovieDetailActivity.class);
            intent.putExtra("movie", movie);
            startActivity(intent);
        });
        rvMovies.setLayoutManager(new LinearLayoutManager(this));
        rvMovies.setAdapter(movieAdapter);

        // Setup Tickets
        ticketList = new ArrayList<>();
        ticketAdapter = new TicketAdapter(ticketList, movieTitles, showtimeTimes);
        rvMyTickets.setLayoutManager(new LinearLayoutManager(this));
        rvMyTickets.setAdapter(ticketAdapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    rvMovies.setVisibility(View.VISIBLE);
                    rvMyTickets.setVisibility(View.GONE);
                } else {
                    rvMovies.setVisibility(View.GONE);
                    rvMyTickets.setVisibility(View.VISIBLE);
                    fetchMyTickets();
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        fetchMovies();
        prepareTicketData();
    }

    private void navigateToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            mAuth.signOut();
            navigateToLogin();
            return true;
        } else if (itemId == R.id.action_reset_data) {
            resetAndRebuildData();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void fetchMovies() {
        db.collection("movies").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                movieList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Movie movie = document.toObject(Movie.class);
                    movie.setId(document.getId());
                    movieList.add(movie);
                }
                movieAdapter.notifyDataSetChanged();
                if (movieList.isEmpty()) seedData();
            }
        });
    }

    private void prepareTicketData() {
        // Load mapping for better display
        db.collection("showtimes").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                showtimeTimes.put(doc.getId(), doc.getString("time"));
                String mId = doc.getString("movieId");
                db.collection("movies").document(mId).get().addOnSuccessListener(mDoc -> {
                    movieTitles.put(doc.getId(), mDoc.getString("title"));
                });
            }
        });
    }

    private void fetchMyTickets() {
        String userId = mAuth.getUid();
        if (userId == null) return;

        db.collection("tickets")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    ticketList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Ticket ticket = doc.toObject(Ticket.class);
                        ticket.setId(doc.getId());
                        ticketList.add(ticket);
                    }
                    ticketAdapter.notifyDataSetChanged();
                });
    }

    private void resetAndRebuildData() {
        db.collection("movies").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                db.collection("movies").document(doc.getId()).delete();
            }
            seedData();
        });
    }

    private void seedData() {
        List<Movie> initialMovies = new ArrayList<>();
        initialMovies.add(new Movie("The Dark Knight", "Batman đối mặt với Joker tại thành phố Gotham.", "Hành động", "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDp9QmSbmzXwsZ0suY4.jpg", 9.0));
        initialMovies.add(new Movie("Spirited Away", "Cô bé Chihiro lạc vào thế giới linh hồn.", "Hoạt hình", "https://image.tmdb.org/t/p/w500/39wmItIW9p4mBAbA31vXMLo7m9n.jpg", 8.6));
        initialMovies.add(new Movie("Interstellar", "Hành trình xuyên không gian cứu nhân loại.", "Viễn tưởng", "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlSv7rP.jpg", 8.6));
        initialMovies.add(new Movie("The Matrix", "Khám phá sự thật đằng sau thế giới giả lập.", "Hành động", "https://image.tmdb.org/t/p/w500/f89U3Y9S7XySws9uHED9Rv0Ydls.jpg", 8.7));
        initialMovies.add(new Movie("Spider-Man: No Way Home", "Peter Parker và đa vũ trụ.", "Hành động", "https://image.tmdb.org/t/p/w500/1g0zzvWwsFp7J3JPySvcWpSMCiR.jpg", 8.2));
        initialMovies.add(new Movie("Your Name", "Câu chuyện tình cảm hoán đổi thân xác.", "Hoạt hình", "https://image.tmdb.org/t/p/w500/q719js0o7v7thZel2I9pSxiqQpH.jpg", 8.5));

        Theater theater = new Theater();
        theater.setName("CGV Vincom Bà Triệu");
        theater.setLocation("191 Bà Triệu, Hà Nội");

        db.collection("theaters").add(theater).addOnSuccessListener(theaterDoc -> {
            String theaterId = theaterDoc.getId();
            String[] times = {"09:00", "12:00", "15:00", "18:00", "21:00"};
            for (Movie movie : initialMovies) {
                db.collection("movies").add(movie).addOnSuccessListener(movieDoc -> {
                    String movieId = movieDoc.getId();
                    for (String time : times) {
                        Showtime showtime = new Showtime();
                        showtime.setMovieId(movieId);
                        showtime.setTheaterId(theaterId);
                        showtime.setTime(time);
                        showtime.setPrice(95000);
                        db.collection("showtimes").add(showtime);
                    }
                    fetchMovies();
                });
            }
        });
    }
}
