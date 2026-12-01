package com.haui.tripweave.ui.trips;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.haui.tripweave.MainActivity;
import com.haui.tripweave.R;
import com.haui.tripweave.database.DatabaseHelper;
import com.haui.tripweave.database.TripDAO;
import com.haui.tripweave.model.Trip;
import com.haui.tripweave.ui.expenses.ExpenseFragment;
import com.haui.tripweave.ui.stops.ItineraryFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TripFragment extends Fragment {

    private TripDAO tripDAO;
    private TripAdapter adapter;
    private List<Trip> allTrips;
    private List<Trip> filteredTrips;

    private RecyclerView rvTrips;
    private TextView tvTotalTrips, tvTotalStops, tvTotalPlaces;
    private String currentStatus = "ALL";
    private Button btnStatAll, btnStatUpcoming, btnStatOngoing, btnStatDone;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_trip, container, false);
        tripDAO = new TripDAO(getContext());

        rvTrips = view.findViewById(R.id.rvTrips);
        tvTotalTrips = view.findViewById(R.id.tvTotalTrips);
        tvTotalStops = view.findViewById(R.id.tvTotalStops);
        tvTotalPlaces = view.findViewById(R.id.tvTotalPlaces);

        Button btnAddTrip = view.findViewById(R.id.btnAddTrip);
        btnAddTrip.setOnClickListener(v -> showAddEditDialog(null));

        setupStatusChips(view);

        rvTrips.setLayoutManager(new LinearLayoutManager(getContext()));
        allTrips = tripDAO.getAllTrips();
        filteredTrips = new ArrayList<>(allTrips);

        adapter = new TripAdapter(getContext(), filteredTrips, new TripAdapter.OnTripActionListener() {
            @Override
            public void onEdit(Trip trip) {
                showAddEditDialog(trip);
            }

            @Override
            public void onDelete(Trip trip) {
                confirmDelete(trip);
            }

            @Override
            public void onGoStops(Trip trip) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToFragment(ItineraryFragment.newInstance(trip.getId()), R.id.nav_stops);
                }
            }

            @Override
            public void onGoExpenses(Trip trip) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToFragment(ExpenseFragment.newInstance(trip.getId()), R.id.nav_expenses);
                }
            }
        });
        rvTrips.setAdapter(adapter);

        updateStats();
        return view;
    }

    private void updateStats() {
        tvTotalTrips.setText(String.valueOf(allTrips.size()));
        // Note: Count stops and places if required. For now just set as placeholders or 0.
        // Actually, let's keep it simple.
    }

    private void setupStatusChips(View view) {
        btnStatAll = view.findViewById(R.id.btnStatAll);
        btnStatUpcoming = view.findViewById(R.id.btnStatUpcoming);
        btnStatOngoing = view.findViewById(R.id.btnStatOngoing);
        btnStatDone = view.findViewById(R.id.btnStatDone);

        View.OnClickListener clickListener = v -> {
            resetChips();
            Button b = (Button) v;
            b.setBackgroundTintList(getResources().getColorStateList(R.color.green));
            b.setTextColor(getResources().getColor(R.color.white));

            if (v.getId() == R.id.btnStatAll) currentStatus = "ALL";
            else if (v.getId() == R.id.btnStatUpcoming) currentStatus = "Sắp đi";
            else if (v.getId() == R.id.btnStatOngoing) currentStatus = "Đang đi";
            else if (v.getId() == R.id.btnStatDone) currentStatus = "Hoàn thành";

            filterData();
        };

        btnStatAll.setOnClickListener(clickListener);
        btnStatUpcoming.setOnClickListener(clickListener);
        btnStatOngoing.setOnClickListener(clickListener);
        btnStatDone.setOnClickListener(clickListener);
    }

    private void resetChips() {
        Button[] btns = {btnStatAll, btnStatUpcoming, btnStatOngoing, btnStatDone};
        for (Button b : btns) {
            b.setBackgroundTintList(getResources().getColorStateList(android.R.color.transparent));
            b.setBackgroundColor(Color.parseColor("#F1F5F9"));
            b.setTextColor(getResources().getColor(R.color.muted));
        }
    }

    private void filterData() {
        filteredTrips.clear();
        for (Trip t : allTrips) {
            if (currentStatus.equals("ALL") || t.getStatus().equals(currentStatus)) {
                filteredTrips.add(t);
            }
        }
        adapter.setTrips(filteredTrips);
    }

    private void showAddEditDialog(Trip trip) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_trip, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etDest = dialogView.findViewById(R.id.etDest);
        EditText etBudget = dialogView.findViewById(R.id.etBudget);
        EditText etStart = dialogView.findViewById(R.id.etStart);
        EditText etEnd = dialogView.findViewById(R.id.etEnd);
        Spinner spTransportDialog = dialogView.findViewById(R.id.spTransportDialog);
        Spinner spStatusDialog = dialogView.findViewById(R.id.spStatusDialog);

        String[] transports = {"Xe máy", "Ô tô", "Xe khách"};
        ArrayAdapter<String> transAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, transports);
        transAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTransportDialog.setAdapter(transAdapter);

        String[] statuses = {"Sắp đi", "Đang đi", "Hoàn thành"};
        ArrayAdapter<String> statAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, statuses);
        statAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatusDialog.setAdapter(statAdapter);

        etStart.setOnClickListener(v -> showDatePicker(etStart));
        etEnd.setOnClickListener(v -> showDatePicker(etEnd));

        if (trip != null) {
            etName.setText(trip.getName());
            etDest.setText(trip.getDestination());
            etBudget.setText(String.valueOf(trip.getBudget()));
            etStart.setText(trip.getStartDate());
            etEnd.setText(trip.getEndDate());
            for (int i=0; i<transports.length; i++) {
                if (transports[i].equals(trip.getTransport())) spTransportDialog.setSelection(i);
            }
            for (int i=0; i<statuses.length; i++) {
                if (statuses[i].equals(trip.getStatus())) spStatusDialog.setSelection(i);
            }
        } else {
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
            etStart.setText(today);
            etEnd.setText(today);
            etBudget.setText("1000000");
        }

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập tên chuyến đi", Toast.LENGTH_SHORT).show();
                return;
            }

            long budget = 0;
            try { budget = Long.parseLong(etBudget.getText().toString().trim()); } catch (Exception ignored) {}

            Trip t = (trip != null) ? trip : new Trip();
            t.setName(name);
            t.setDestination(etDest.getText().toString().trim());
            t.setBudget(budget);
            t.setStartDate(etStart.getText().toString().trim());
            t.setEndDate(etEnd.getText().toString().trim());
            t.setTransport(spTransportDialog.getSelectedItem().toString());
            t.setStatus(spStatusDialog.getSelectedItem().toString());
            t.setPeopleCount(1); // default
            t.setNote("");

            if (trip == null) {
                tripDAO.insertTrip(t);
                Toast.makeText(getContext(), "Thêm mới thành công!", Toast.LENGTH_SHORT).show();
            } else {
                tripDAO.updateTrip(t);
                Toast.makeText(getContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            }

            reloadList();
            dialog.dismiss();
        });

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void showDatePicker(EditText et) {
        Calendar c = Calendar.getInstance();
        String[] parts = et.getText().toString().split("-");
        if (parts.length == 3) {
            try { c.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])-1, Integer.parseInt(parts[2])); }
            catch (Exception ignored) {}
        }
        new DatePickerDialog(getContext(), (picker, y, m, d) -> {
            et.setText(String.format(Locale.ROOT, "%04d-%02d-%02d", y, m+1, d));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void confirmDelete(Trip trip) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xóa chuyến đi")
                .setMessage("Bạn có chắc chắn muốn xóa '" + trip.getName() + "' không? Các điểm dừng và chi tiêu thuộc chuyến này sẽ bị xóa theo.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    tripDAO.deleteTrip(trip.getId());
                    reloadList();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void reloadList() {
        allTrips = tripDAO.getAllTrips();
        updateStats();
        filterData();
    }
}
