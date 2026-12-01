package com.haui.tripweave.ui.stops;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.haui.tripweave.R;
import com.haui.tripweave.database.DatabaseHelper;
import com.haui.tripweave.database.StopDAO;
import com.haui.tripweave.model.Stop;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItineraryFragment extends Fragment {
    public static final String EXTRA_TRIP_ID = "TRIP_ID";

    private DatabaseHelper helper;
    private StopDAO dao;

    private Spinner spTrip;
    private TextView tvTicketTotal, tvBudget, tvCount, tvEmpty;
    private ListView lvStops;
    private Button btnAddStop;

    private final List<StopDAO.TripRef> trips = new ArrayList<>();
    private final List<Stop> stops = new ArrayList<>();
    private StopAdapter adapter;

    private StopDAO.TripRef activeTrip;
    private long preferredTripId = -1;

    public static ItineraryFragment newInstance(long tripId) {
        ItineraryFragment fragment = new ItineraryFragment();
        Bundle args = new Bundle();
        args.putLong(EXTRA_TRIP_ID, tripId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_itinerary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(root, savedInstanceState);

        helper = new DatabaseHelper(getContext());
        dao = new StopDAO(helper);

        if (getArguments() != null) {
            preferredTripId = getArguments().getLong(EXTRA_TRIP_ID, -1);
        }

        spTrip = root.findViewById(R.id.spTrip);
        tvTicketTotal = root.findViewById(R.id.tvTicketTotal);
        tvBudget = root.findViewById(R.id.tvBudget);
        tvCount = root.findViewById(R.id.tvCount);
        tvEmpty = root.findViewById(R.id.tvEmpty);
        lvStops = root.findViewById(R.id.lvStops);
        btnAddStop = root.findViewById(R.id.btnAddStop);

        adapter = new StopAdapter(getContext(), stops);
        lvStops.setAdapter(adapter);
        lvStops.setEmptyView(tvEmpty);
        registerForContextMenu(lvStops);

        spTrip.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                activeTrip = trips.get(position);
                refreshStops();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnAddStop.setOnClickListener(v -> showStopDialog(null));
        loadTrips();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (dao != null && spTrip != null) loadTrips();
    }

    private void loadTrips() {
        if (getContext() == null) return;
        long selectedId = (activeTrip != null) ? activeTrip.id : preferredTripId;

        trips.clear();
        trips.addAll(dao.getTrips());

        ArrayAdapter<StopDAO.TripRef> tripAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item, trips);
        tripAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTrip.setAdapter(tripAdapter);

        activeTrip = null;
        int index = 0;
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).id == selectedId) {
                index = i;
                break;
            }
        }
        if (!trips.isEmpty()) {
            activeTrip = trips.get(index);
            spTrip.setSelection(index);
        }
        preferredTripId = -1;
        refreshStops();
    }

    private void refreshStops() {
        stops.clear();
        long ticketTotal = 0;
        long budget = 0;

        if (activeTrip != null) {
            stops.addAll(dao.getStopsByTrip(activeTrip.id));
            ticketTotal = dao.getTotalTicket(activeTrip.id);
            budget = activeTrip.budget;
        }
        adapter.notifyDataSetChanged();

        tvTicketTotal.setText(StopAdapter.currency(ticketTotal));
        tvBudget.setText(StopAdapter.currency(budget));
        tvCount.setText("Timeline điểm dừng (" + stops.size() + " điểm)");
        btnAddStop.setEnabled(activeTrip != null);

        if (activeTrip == null) {
            tvEmpty.setText("Chưa có chuyến đi. Hãy tạo chuyến đi mới.");
        } else {
            tvEmpty.setText("Chuyến đi này chưa có điểm dừng nào.\nBấm \"+ Thêm điểm dừng\" để bắt đầu.");
        }
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (getActivity() == null) return;
        getActivity().getMenuInflater().inflate(R.menu.menu_stop_context, menu);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        menu.setHeaderTitle(stops.get(info.position).placeName);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        int position = info.position;
        Stop stop = stops.get(position);
        int itemId = item.getItemId();

        if (itemId == R.id.menu_move_up) {
            moveStop(position, -1);
        } else if (itemId == R.id.menu_move_down) {
            moveStop(position, 1);
        } else if (itemId == R.id.menu_edit) {
            showStopDialog(stop);
        } else if (itemId == R.id.menu_open_map) {
            openMap(stop);
        } else if (itemId == R.id.menu_delete) {
            confirmDelete(stop);
        } else {
            return super.onContextItemSelected(item);
        }
        return true;
    }

    private void moveStop(int position, int direction) {
        int target = position + direction;
        if (target < 0 || target >= stops.size()) {
            toast("Không thể di chuyển thêm");
            return;
        }
        dao.swapOrder(stops.get(position), stops.get(target));
        refreshStops();
        toast("Đã đổi thứ tự điểm dừng");
    }

    private void showStopDialog(Stop editing) {
        if (activeTrip == null || getContext() == null) return;
        List<StopDAO.PlaceRef> places = dao.getPlaces();
        if (places.isEmpty()) {
            toast("Kho địa điểm đang trống. Hãy thêm địa điểm.");
            return;
        }

        View root = LayoutInflater.from(getContext()).inflate(R.layout.dialog_stop, null);
        Spinner spPlace = root.findViewById(R.id.spPlace);
        EditText etTime = root.findViewById(R.id.etArrivalTime);
        EditText etNote = root.findViewById(R.id.etStopNote);

        ArrayAdapter<StopDAO.PlaceRef> placeAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item, places);
        placeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPlace.setAdapter(placeAdapter);

        if (editing == null) {
            etTime.setText("08:00");
        } else {
            etTime.setText(editing.arrivalTime);
            etNote.setText(editing.note);
            for (int i = 0; i < places.size(); i++) {
                if (places.get(i).id == editing.placeId) {
                    spPlace.setSelection(i);
                    break;
                }
            }
        }

        etTime.setOnClickListener(v -> {
            int hour = 8;
            int minute = 0;
            String[] parts = etTime.getText().toString().split(":");
            if (parts.length == 2) {
                try {
                    hour = Integer.parseInt(parts[0]);
                    minute = Integer.parseInt(parts[1]);
                } catch (NumberFormatException ex) {
                }
            }
            new TimePickerDialog(getContext(),
                    (picker, h, m) -> etTime.setText(String.format(Locale.ROOT, "%02d:%02d", h, m)),
                    hour, minute, true).show();
        });

        new AlertDialog.Builder(getContext())
                .setTitle(editing == null ? "Thêm điểm dừng vào lịch trình" : "Cập nhật điểm dừng")
                .setView(root)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    StopDAO.PlaceRef place = (StopDAO.PlaceRef) spPlace.getSelectedItem();
                    String time = etTime.getText().toString().trim();
                    String note = etNote.getText().toString().trim();
                    if (time.isEmpty()) time = "08:00";

                    if (editing == null) {
                        long newId = dao.insert(activeTrip.id, place.id, time, note);
                        toast(newId > 0 ? "Đã thêm điểm dừng" : "Không thêm được điểm dừng");
                    } else {
                        boolean ok = dao.update(editing.id, place.id, time, note);
                        toast(ok ? "Đã cập nhật điểm dừng" : "Không cập nhật được điểm dừng");
                    }
                    refreshStops();
                })
                .show();
    }

    private void confirmDelete(Stop stop) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Xóa điểm dừng?")
                .setMessage("Xóa " + stop.placeName + " khỏi lịch trình?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (dao.delete(stop.id)) {
                        toast("Đã xóa điểm dừng");
                        refreshStops();
                    } else {
                        toast("Không xóa được điểm dừng");
                    }
                })
                .show();
    }

    private void openMap(Stop stop) {
        Uri uri = Uri.parse("geo:" + stop.lat + "," + stop.lng + "?q=" + Uri.encode(stop.placeName));
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            toast("Máy chưa có ứng dụng bản đồ");
        }
    }

    private void toast(String message) {
        if (getContext() != null) Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (helper != null) helper.close();
    }
}
