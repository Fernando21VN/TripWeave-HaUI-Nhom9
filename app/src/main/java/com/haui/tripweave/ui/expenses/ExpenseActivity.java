package com.haui.tripweave.ui.expenses;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.haui.tripweave.R;
import com.haui.tripweave.database.DatabaseHelper;
import com.haui.tripweave.database.ExpenseDAO;
import com.haui.tripweave.model.Expense;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Module 5 - Le Tien Hung. Independent Android Java + SQLite expense CRUD.
 * Integration contract: start ExpenseActivity with EXTRA_TRIP_ID (long/int).
 * DatabaseHelper belongs to the team's shared Database module.
 */
public class ExpenseActivity extends Activity {
    private static final int REQUEST_SAVE_TXT = 501;
    private static final List<String> CATEGORIES = Arrays.asList(
            "Ăn uống", "Vé tham quan", "Xăng xe", "Khách sạn", "Khác", "Di chuyển");

    private DatabaseHelper helper;
    private ExpenseDAO dao;
    private Spinner spTrips;
    private ProgressBar budgetBar;
    private TextView tvSpent, tvBudget, tvRemaining, tvCount, tvEmpty;
    private ListView listView;
    private Button btnAdd, btnExport, btnShare;
    private final List<ExpenseDAO.TripRef> trips = new ArrayList<>();
    private final List<Expense> expenses = new ArrayList<>();
    private ExpenseAdapter adapter;
    private ExpenseDAO.TripRef activeTrip;
    private long preferredTripId = -1;
    private String pendingReport;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense);
        helper = new DatabaseHelper(this);
        dao = new ExpenseDAO(helper);
        preferredTripId = getIntent().getLongExtra(ExpenseContract.EXTRA_TRIP_ID, -1L);
        if (preferredTripId < 0 && getIntent().hasExtra(ExpenseContract.EXTRA_TRIP_ID)) {
            preferredTripId = getIntent().getIntExtra(ExpenseContract.EXTRA_TRIP_ID, -1);
        }
        spTrips = findViewById(R.id.spTrip);
        budgetBar = findViewById(R.id.progressBudget);
        tvSpent = findViewById(R.id.tvSpent);
        tvBudget = findViewById(R.id.tvBudget);
        tvRemaining = findViewById(R.id.tvRemaining);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        listView = findViewById(R.id.lvExpenses);
        btnAdd = findViewById(R.id.btnAddExpense);
        btnExport = findViewById(R.id.btnExport);
        btnShare = findViewById(R.id.btnShare);
        adapter = new ExpenseAdapter(this, expenses);
        listView.setAdapter(adapter);
        listView.setEmptyView(tvEmpty);
        listView.setOnItemClickListener((parent, view, pos, id) -> showExpenseDialog(expenses.get(pos)));
        listView.setOnItemLongClickListener((parent, view, pos, id) -> {
            confirmDelete(expenses.get(pos));
            return true;
        });
        btnAdd.setOnClickListener(v -> showExpenseDialog(null));
        btnExport.setOnClickListener(v -> exportTxt());
        btnShare.setOnClickListener(v -> shareExpenses());
        spTrips.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                activeTrip = pos >= 0 && pos < trips.size() ? trips.get(pos) : null;
                refreshExpenseList();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {
                activeTrip = null;
                refreshExpenseList();
            }
        });
        loadTrips();
    }

    @Override protected void onResume() {
        super.onResume();
        // Refresh data after teammate TripListActivity has inserted/edited a trip.
        if (dao != null && spTrips != null) loadTrips();
    }

    private void loadTrips() {
        long selected = activeTrip == null ? preferredTripId : activeTrip.id;
        trips.clear(); trips.addAll(dao.getTrips());
        ArrayAdapter<ExpenseDAO.TripRef> tripAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, trips);
        tripAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTrips.setAdapter(tripAdapter);
        int index = 0;
        for (int i=0; i<trips.size(); i++) if (trips.get(i).id == selected) {index=i;break;}
        if (trips.isEmpty()) {
            activeTrip = null;
        } else {
            activeTrip = trips.get(index);
            spTrips.setSelection(index);
        }
        preferredTripId = -1;
        refreshExpenseList();
    }

    private void refreshExpenseList() {
        expenses.clear();
        if (activeTrip != null) expenses.addAll(dao.getByTrip(activeTrip.id));
        adapter.notifyDataSetChanged();
        long spent = activeTrip == null ? 0 : dao.getTotalSpent(activeTrip.id);
        long budget = activeTrip == null ? 0 : activeTrip.budget;
        tvSpent.setText(ExpenseAdapter.currency(spent));
        tvBudget.setText(ExpenseAdapter.currency(budget));
        tvCount.setText("Danh sách khoản chi (" + expenses.size() + ")");
        if (activeTrip == null) {
            tvRemaining.setText("Chưa có chuyến đi. Hãy tạo chuyến ở Module 3.");
        } else if (budget <= 0) {
            tvRemaining.setText("Ngân sách chưa được thiết lập");
        } else if (spent > budget) {
            tvRemaining.setText("Vượt ngân sách: " + ExpenseAdapter.currency(spent - budget));
        } else {
            tvRemaining.setText("Còn dư: " + ExpenseAdapter.currency(budget - spent));
        }
        int percentage = budget > 0 ? (int) Math.min(100L, spent >= budget ? 100L : spent*100L/budget) : 0;
        budgetBar.setProgress(percentage);
        int color = spent >= budget && budget > 0 ? 0xFFDC2626 : (percentage >= 80 ? 0xFFF59E0B : 0xFFB7F7D5);
        budgetBar.setProgressTintList(ColorStateList.valueOf(color));
        btnAdd.setEnabled(activeTrip != null);
        btnShare.setEnabled(activeTrip != null);
        btnExport.setEnabled(activeTrip != null);
        tvEmpty.setText(activeTrip == null ? "Chưa có chuyến đi. Hãy thêm chuyến từ Module 3." :
                "Chưa có khoản chi. Bấm “Ghi khoản chi” để bắt đầu.");
    }

    private void showExpenseDialog(Expense editing) {
        if (activeTrip == null) return;
        View root = getLayoutInflater().inflate(R.layout.dialog_expense, null);
        EditText name = root.findViewById(R.id.etExpenseTitle);
        EditText amount = root.findViewById(R.id.etAmount);
        EditText date = root.findViewById(R.id.etDate);
        EditText note = root.findViewById(R.id.etNote);
        Spinner category = root.findViewById(R.id.spCategory);
        ArrayAdapter<String> cats = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        cats.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(cats);
        date.setText(editing == null ? isoDateToday() : editing.spentDate);
        date.setOnClickListener(v -> {
            Calendar c=Calendar.getInstance();
            String[] parts=date.getText().toString().split("-");
            if (parts.length == 3) {
                try {c.set(Integer.parseInt(parts[0]),Integer.parseInt(parts[1])-1,Integer.parseInt(parts[2]));}
                catch (NumberFormatException ignored) {}
            }
            new DatePickerDialog(this,(picker,y,m,d)->date.setText(String.format(Locale.ROOT,
                    "%04d-%02d-%02d",y,m+1,d)),c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
        });
        if (editing != null) {
            name.setText(editing.title);
            amount.setText(Long.toString(editing.amount));
            note.setText(editing.note);
            int catIndex=CATEGORIES.indexOf(editing.category);
            if (catIndex >= 0) category.setSelection(catIndex);
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing == null ? "Ghi khoản chi thực tế" : "Sửa khoản chi")
                .setView(root)
                .setNegativeButton("Hủy",(d,w)->{})
                .setPositiveButton("Lưu",null)
                .create();
        dialog.setOnShowListener(ignore->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String title=name.getText().toString().trim();
            String rawAmount=amount.getText().toString().trim();
            if (title.isEmpty()) {name.setError("Nhập tên khoản chi");return;}
            long value;
            try { value=Long.parseLong(rawAmount); }
            catch(NumberFormatException ex) {amount.setError("Nhập số tiền hợp lệ");return;}
            if(value<=0) {amount.setError("Số tiền phải lớn hơn 0");return;}
            long id=editing == null ? 0 : editing.id;
            Expense next=new Expense(id,activeTrip.id,title,(String)category.getSelectedItem(),value,
                    date.getText().toString(),note.getText().toString().trim());
            try {
                if(editing==null)dao.insert(next);
                else if(!dao.update(next)){toast("Không tìm thấy khoản chi để sửa");return;}
                refreshExpenseList();dialog.dismiss();toast(editing==null?"Đã thêm khoản chi":"Đã cập nhật khoản chi");
            } catch(Exception ex) {toast("Không lưu được: "+ex.getMessage());}
        }));
        dialog.show();
    }

    private void confirmDelete(Expense item) {
        new AlertDialog.Builder(this).setTitle("Xóa khoản chi?")
                .setMessage("Xóa “"+item.title+"” khỏi chuyến đi này?")
                .setNegativeButton("Hủy",null)
                .setPositiveButton("Xóa",(d,which)->{
                    if(dao.delete(item.id,item.tripId)) {
                        refreshExpenseList();toast("Đã xóa khoản chi");
                    } else toast("Không thể xóa khoản chi");
                }).show();
    }

    private void exportTxt() {
        if(activeTrip==null)return;
        try {
            pendingReport=ExpenseReportWriter.buildReport(helper,activeTrip,dao.getByTrip(activeTrip.id));
            java.io.File local=ExpenseReportWriter.writePrivateFile(this,activeTrip.id,pendingReport);
            // Besides an app-private FileOutputStream demo, let the user save a visible .txt via SAF.
            Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TITLE,local.getName());
            startActivityForResult(intent,REQUEST_SAVE_TXT);
            toast("Đã ghi file nội bộ; chọn nơi lưu để xuất file TXT");
        } catch(Exception ex) {toast("Lỗi xuất file: "+ex.getMessage());}
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==REQUEST_SAVE_TXT && resultCode==RESULT_OK && data!=null && data.getData()!=null && pendingReport!=null){
            try(OutputStream out=getContentResolver().openOutputStream(data.getData())){
                if(out==null)throw new IllegalStateException("Không mở được file để ghi");
                out.write(pendingReport.getBytes(StandardCharsets.UTF_8));
                toast("Đã lưu file hóa đơn TXT thành công");
            } catch(Exception ex) {toast("Không lưu được file: "+ex.getMessage());}
        }
        if(requestCode==REQUEST_SAVE_TXT)pendingReport=null;
    }

    private void shareExpenses() {
        if(activeTrip==null)return;
        String text=ExpenseReportWriter.buildReport(helper,activeTrip,dao.getByTrip(activeTrip.id));
        Intent intent=new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT,"TripWeave - Báo cáo chi tiêu");
        intent.putExtra(Intent.EXTRA_TEXT,text);
        startActivity(Intent.createChooser(intent,"Chia sẻ lịch trình & chi tiêu"));
    }
    private static String isoDateToday() {
        return new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new java.util.Date());
    }
    private void toast(String message){Toast.makeText(this,message,Toast.LENGTH_SHORT).show();}
    @Override protected void onDestroy(){super.onDestroy();if(helper!=null)helper.close();}
}
