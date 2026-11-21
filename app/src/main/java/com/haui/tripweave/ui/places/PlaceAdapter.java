package com.haui.tripweave.ui.places;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.haui.tripweave.R;
import com.haui.tripweave.model.Place;

import java.util.List;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {
    private final Context context;
    private List<Place> placeList;
    private final OnPlaceActionListener listener;

    public interface OnPlaceActionListener {
        void onEdit(Place place);
        void onDelete(Place place);
    }

    public PlaceAdapter(Context context, List<Place> placeList, OnPlaceActionListener listener) {
        this.context = context;
        this.placeList = placeList;
        this.listener = listener;
    }

    public void setPlaces(List<Place> places) {
        this.placeList = places;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        Place place = placeList.get(position);

        holder.tvName.setText(place.getName());
        holder.tvProvince.setText("📍 " + place.getProvince());
        holder.tvCategory.setText(place.getCategory());
        holder.tvAddress.setText(place.getAddress());
        holder.tvCost.setText(String.format("%,d đ", place.getEstimatedCost()).replace(',', '.'));
        holder.tvOpenTime.setText(" • 🕒 " + place.getOpenTime());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(place));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(place));

        holder.btnMaps.setOnClickListener(v -> {
            String q = Uri.encode(place.getName() + ", " + place.getProvince());
            Uri gmmIntentUri = Uri.parse("geo:" + place.getLat() + "," + place.getLng() + "?q=" + q);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(mapIntent);
            } else {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + q));
                context.startActivity(webIntent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return placeList != null ? placeList.size() : 0;
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvProvince, tvCategory, tvAddress, tvCost, tvOpenTime;
        ImageButton btnEdit, btnDelete;
        Button btnMaps;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvProvince = itemView.findViewById(R.id.tvProvince);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvCost = itemView.findViewById(R.id.tvCost);
            tvOpenTime = itemView.findViewById(R.id.tvOpenTime);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnMaps = itemView.findViewById(R.id.btnMaps);
        }
    }
}
