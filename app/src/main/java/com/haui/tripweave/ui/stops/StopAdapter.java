package com.haui.tripweave.ui.stops;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.haui.tripweave.R;
import com.haui.tripweave.model.Stop;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Adapter đổ danh sách Stop vào ListView, mỗi dòng dùng layout row_stop.xml */
public class StopAdapter extends BaseAdapter {

    private final List<Stop> stops;
    private final LayoutInflater inflater;

    public StopAdapter(Context context, List<Stop> stops) {
        this.stops = stops;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return stops.size();
    }

    @Override
    public Stop getItem(int position) {
        return stops.get(position);
    }

    @Override
    public long getItemId(int position) {
        return stops.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.row_stop, parent, false);
        }

        Stop s = stops.get(position);

        TextView tvNumber = row.findViewById(R.id.tvStopNumber);
        TextView tvTime = row.findViewById(R.id.tvStopTime);
        TextView tvCategory = row.findViewById(R.id.tvStopCategory);
        TextView tvName = row.findViewById(R.id.tvStopName);
        TextView tvNote = row.findViewById(R.id.tvStopNote);
        TextView tvCost = row.findViewById(R.id.tvStopCost);

        tvNumber.setText(String.valueOf(position + 1));
        tvTime.setText("🕒 " + (s.arrivalTime == null ? "--:--" : s.arrivalTime));
        tvCategory.setText(s.category);
        tvName.setText(s.placeName);
        tvCost.setText("Vé dự kiến: " + currency(s.estimatedCost));

        if (s.note == null || s.note.trim().isEmpty()) {
            tvNote.setVisibility(View.GONE);
        } else {
            tvNote.setVisibility(View.VISIBLE);
            tvNote.setText(s.note);
        }
        return row;
    }

    /** 250000 -> "250.000 đ" */
    public static String currency(long amount) {
        return NumberFormat.getNumberInstance(new Locale("vi", "VN")).format(amount) + " đ";
    }
}