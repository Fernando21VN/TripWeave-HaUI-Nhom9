package com.haui.tripweave.ui.trips;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.haui.tripweave.DatabaseInstaller;
import com.haui.tripweave.R;
import com.haui.tripweave.database.DatabaseHelper;
import com.haui.tripweave.database.TripDAO;
import com.haui.tripweave.model.Trip;
import com.haui.tripweave.ui.expenses.ExpenseActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Module 3: create, browse, edit and delete trips. */
public class TripListActivity extends Activity {
    private static final String[] STATUSES = {"Sắp đi", "Đang đi", "Hoàn thành"};
    private static final String[] TRANSPORTS = {"Xe máy", "Ô tô", "Xe khách", "Máy bay", "Khác"};
    private TripDAO dao;
    private TripAdapter adapter;
    private final List<Trip> trips = new ArrayList<>();
    private ListView list;
    private TextView empty;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        DatabaseInstaller.installOnce(this);
        setContentView(R.layout.activity_trips);
        dao = new TripDAO(new DatabaseHelper(this));
        list = findViewById(R.id.lvTrips);
        empty = findViewById(R.id.tvTripsEmpty);
        adapter = new TripAdapter();
        list.setAdapter(adapter);
        list.setEmptyView(empty);
        findViewById(R.id.btnAddTrip).setOnClickListener(v -> showTripDialog(null));
        list.setOnItemClickListener((parent, view, position, id) -> showTripActions(trips.get(position)));
        loadTrips();
    }

    @Override protected void onResume() {
        super.onResume();
        if (dao != null) loadTrips();
    }

    private void loadTrips() {
        trips.clear();
        trips.addAll(dao.getAll());
        adapter.notifyDataSetChanged();
        ((TextView)findViewById(R.id.tvTripCount)).setText("Chuyến đi của bạn (" + trips.size() + ")");
    }

    private void showTripActions(Trip trip) {
        String[] actions = {"Mở sổ chi tiêu", "Sửa chuyến đi", "Xóa chuyến đi"};
        new AlertDialog.Builder(this).setTitle(trip.name).setItems(actions, (dialog, which) -> {
            if (which == 0) openExpenses(trip);
            else if (which == 1) showTripDialog(trip);
            else confirmDelete(trip);
        }).show();
    }

    private void openExpenses(Trip trip) {
        Intent intent = new Intent(this, ExpenseActivity.class);
        intent.putExtra(TripContract.EXTRA_TRIP_ID, trip.id);
        startActivity(intent);
    }

    private void showTripDialog(Trip editing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_trip, null);
        EditText name = form.findViewById(R.id.etTripName);
        EditText destination = form.findViewById(R.id.etDestination);
        EditText start = form.findViewById(R.id.etStartDate);
        EditText end = form.findViewById(R.id.etEndDate);
        EditText budget = form.findViewById(R.id.etBudget);
        EditText people = form.findViewById(R.id.etPeopleCount);
        EditText note = form.findViewById(R.id.etTripNote);
        Spinner transport = form.findViewById(R.id.spTransport);
        Spinner status = form.findViewById(R.id.spTripStatus);
        setSpinner(transport, TRANSPORTS);
        setSpinner(status, STATUSES);
        if (editing == null) {
            String today = isoDate(Calendar.getInstance());
            start.setText(today);
            end.setText(today);
            budget.setText("0");
            people.setText("1");
        } else {
            name.setText(editing.name);
            destination.setText(editing.destination);
            start.setText(editing.startDate);
            end.setText(editing.endDate);
            budget.setText(Long.toString(editing.budget));
            people.setText(Integer.toString(editing.peopleCount));
            note.setText(editing.note);
            transport.setSelection(indexOf(TRANSPORTS, editing.transport));
            status.setSelection(indexOf(STATUSES, editing.status));
        }
        start.setOnClickListener(v -> chooseDate(start));
        end.setOnClickListener(v -> chooseDate(end));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing == null ? "Tạo chuyến đi" : "Sửa chuyến đi")
                .setView(form).setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String tripName = name.getText().toString().trim();
            String place = destination.getText().toString().trim();
            String dateStart = start.getText().toString().trim();
            String dateEnd = end.getText().toString().trim();
            if (tripName.isEmpty()) { name.setError("Nhập tên chuyến đi"); return; }
            if (place.isEmpty()) { destination.setError("Nhập điểm đến"); return; }
            if (!isIsoDate(dateStart) || !isIsoDate(dateEnd)) { toast("Hãy chọn ngày đi và ngày về hợp lệ"); return; }
            if (dateEnd.compareTo(dateStart) < 0) { end.setError("Ngày về phải từ ngày đi trở đi"); return; }
            long budgetValue;
            int peopleValue;
            try { budgetValue = Long.parseLong(budget.getText().toString().trim()); }
            catch (NumberFormatException ex) { budget.setError("Nhập ngân sách hợp lệ"); return; }
            try { peopleValue = Integer.parseInt(people.getText().toString().trim()); }
            catch (NumberFormatException ex) { people.setError("Nhập số người hợp lệ"); return; }
            if (budgetValue < 0) { budget.setError("Ngân sách không được âm"); return; }
            if (peopleValue < 1) { people.setError("Số người phải từ 1 trở lên"); return; }
            Trip trip = new Trip(editing == null ? 0 : editing.id, tripName, place,
                    dateStart, dateEnd, budgetValue, peopleValue,
                    (String)transport.getSelectedItem(), (String)status.getSelectedItem(),
                    note.getText().toString().trim());
            try {
                if (editing == null) dao.insert(trip);
                else if (!dao.update(trip)) { toast("Không tìm thấy chuyến đi để sửa"); return; }
                loadTrips();
                dialog.dismiss();
                toast(editing == null ? "Đã tạo chuyến đi" : "Đã cập nhật chuyến đi");
            } catch (Exception ex) { toast("Không lưu được chuyến đi: " + ex.getMessage()); }
        }));
        dialog.show();
    }

    private void confirmDelete(Trip trip) {
        new AlertDialog.Builder(this).setTitle("Xóa chuyến đi?")
                .setMessage("Xóa “" + trip.name + "”? Các điểm dừng và khoản chi gắn với chuyến đi này cũng sẽ bị xóa.")
                .setNegativeButton("Hủy", null).setPositiveButton("Xóa", (d, w) -> {
                    try {
                        if (dao.delete(trip.id)) { loadTrips(); toast("Đã xóa chuyến đi"); }
                        else toast("Không tìm thấy chuyến đi");
                    } catch (Exception ex) { toast("Không xóa được chuyến đi: " + ex.getMessage()); }
                }).show();
    }

    private void setSpinner(Spinner spinner, String[] values) {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, values);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
    }

    private int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(value)) return i;
        return 0;
    }

    private void chooseDate(EditText field) {
        Calendar calendar = Calendar.getInstance();
        String[] parts = field.getText().toString().split("-");
        if (parts.length == 3) try {
            calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]));
        } catch (NumberFormatException ignored) { }
        new DatePickerDialog(this, (picker, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day);
            field.setText(isoDate(chosen));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private static String isoDate(Calendar calendar) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d", calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
    }

    private boolean isIsoDate(String value) {
        if (!value.matches("\\d{4}-\\d{2}-\\d{2}")) return false;
        try {
            int year = Integer.parseInt(value.substring(0, 4));
            int month = Integer.parseInt(value.substring(5, 7));
            int day = Integer.parseInt(value.substring(8, 10));
            Calendar date = Calendar.getInstance();
            date.setLenient(false);
            date.clear();
            date.set(year, month - 1, day);
            date.getTime();
            return true;
        } catch (Exception ex) { return false; }
    }

    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }

    private final class TripAdapter extends BaseAdapter {
        @Override public int getCount() { return trips.size(); }
        @Override public Object getItem(int position) { return trips.get(position); }
        @Override public long getItemId(int position) { return trips.get(position).id; }
        @Override public View getView(int position, View convertView, ViewGroup parent) {
            View row = convertView == null ? LayoutInflater.from(TripListActivity.this)
                    .inflate(R.layout.row_trip, parent, false) : convertView;
            Trip trip = trips.get(position);
            ((TextView)row.findViewById(R.id.tvTripName)).setText(trip.name);
            ((TextView)row.findViewById(R.id.tvTripDestination)).setText(trip.destination + "  •  " + trip.startDate + " → " + trip.endDate);
            ((TextView)row.findViewById(R.id.tvTripDetails)).setText(trip.status + "  •  " + trip.peopleCount + " người  •  " + currency(trip.budget));
            Button expense = row.findViewById(R.id.btnTripExpenses);
            expense.setOnClickListener(v -> openExpenses(trip));
            return row;
        }
    }

    private static String currency(long amount) {
        return NumberFormat.getNumberInstance(new Locale("vi", "VN")).format(amount) + " ₫";
    }
}
