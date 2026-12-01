package com.haui.tripweave.ui.trips;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.haui.tripweave.R;
import com.haui.tripweave.model.Trip;

import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {
    private final Context context;
    private List<Trip> tripList;
    private final OnTripActionListener listener;

    public interface OnTripActionListener {
        void onEdit(Trip trip);
        void onDelete(Trip trip);
        void onGoStops(Trip trip);
        void onGoExpenses(Trip trip);
    }

    public TripAdapter(Context context, List<Trip> tripList, OnTripActionListener listener) {
        this.context = context;
        this.tripList = tripList;
        this.listener = listener;
    }

    public void setTrips(List<Trip> trips) {
        this.tripList = trips;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);

        holder.tvName.setText(trip.getName());
        holder.tvStatus.setText(trip.getStatus());
        holder.tvTransport.setText(trip.getTransport());
        holder.tvDate.setText(trip.getDestination() + " • " + trip.getStartDate() + " -> " + trip.getEndDate());
        holder.tvBudget.setText(String.format("%,d đ", trip.getBudget()).replace(',', '.'));

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(trip));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(trip));
        holder.btnGoStops.setOnClickListener(v -> listener.onGoStops(trip));
        holder.btnGoExpenses.setOnClickListener(v -> listener.onGoExpenses(trip));
    }

    @Override
    public int getItemCount() {
        return tripList != null ? tripList.size() : 0;
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStatus, tvTransport, tvDate, tvBudget;
        ImageButton btnEdit, btnDelete;
        Button btnGoStops, btnGoExpenses;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTransport = itemView.findViewById(R.id.tvTransport);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvBudget = itemView.findViewById(R.id.tvBudget);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnGoStops = itemView.findViewById(R.id.btnGoStops);
            btnGoExpenses = itemView.findViewById(R.id.btnGoExpenses);
        }
    }
}
