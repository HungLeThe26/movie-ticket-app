package com.example.movie_ticket_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.movie_ticket_app.R;
import com.example.movie_ticket_app.models.Ticket;

import java.util.List;
import java.util.Map;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    private List<Ticket> ticketList;
    private Map<String, String> movieTitles; // movieId -> title
    private Map<String, String> showtimeTimes; // showtimeId -> time

    public TicketAdapter(List<Ticket> ticketList, Map<String, String> movieTitles, Map<String, String> showtimeTimes) {
        this.ticketList = ticketList;
        this.movieTitles = movieTitles;
        this.showtimeTimes = showtimeTimes;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        Ticket ticket = ticketList.get(position);
        
        String showtimeId = ticket.getShowtimeId();
        String time = showtimeTimes.getOrDefault(showtimeId, "N/A");
        
        holder.tvMovieTitle.setText(movieTitles.getOrDefault(showtimeId, "Phim"));
        holder.tvTime.setText("Giờ chiếu: " + time);
        holder.tvSeat.setText("Ghế: " + ticket.getSeatNumber());
        holder.tvTicketId.setText("Mã vé: " + ticket.getId().substring(0, 8).toUpperCase());
    }

    @Override
    public int getItemCount() {
        return ticketList.size();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView tvMovieTitle, tvTime, tvSeat, tvTicketId;

        public TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMovieTitle = itemView.findViewById(R.id.tvTicketMovieTitle);
            tvTime = itemView.findViewById(R.id.tvTicketTime);
            tvSeat = itemView.findViewById(R.id.tvTicketSeat);
            tvTicketId = itemView.findViewById(R.id.tvTicketId);
        }
    }
}
