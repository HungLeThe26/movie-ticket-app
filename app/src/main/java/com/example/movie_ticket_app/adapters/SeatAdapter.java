package com.example.movie_ticket_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.movie_ticket_app.R;

import java.util.ArrayList;
import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private List<String> availableSeats;
    private List<String> selectedSeats = new ArrayList<>();
    private List<String> occupiedSeats;
    private OnSeatClickListener listener;

    public interface OnSeatClickListener {
        void onSeatClick(List<String> selectedSeats);
    }

    public SeatAdapter(List<String> availableSeats, List<String> occupiedSeats, OnSeatClickListener listener) {
        this.availableSeats = availableSeats;
        this.occupiedSeats = occupiedSeats;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        String seat = availableSeats.get(position);
        holder.tvSeat.setText(seat);

        if (occupiedSeats.contains(seat)) {
            holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_occupied);
            holder.tvSeat.setEnabled(false);
        } else if (selectedSeats.contains(seat)) {
            holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_selected);
            holder.tvSeat.setEnabled(true);
        } else {
            holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_available);
            holder.tvSeat.setEnabled(true);
        }

        holder.itemView.setOnClickListener(v -> {
            if (occupiedSeats.contains(seat)) return;

            if (selectedSeats.contains(seat)) {
                selectedSeats.remove(seat);
            } else {
                selectedSeats.add(seat);
            }
            notifyItemChanged(position);
            listener.onSeatClick(selectedSeats);
        });
    }

    @Override
    public int getItemCount() {
        return availableSeats.size();
    }

    public List<String> getSelectedSeats() {
        return selectedSeats;
    }

    static class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeat;

        public SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeat = (TextView) itemView;
        }
    }
}
