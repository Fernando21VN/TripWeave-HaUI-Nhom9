package com.haui.tripweave.ui.expenses;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.haui.tripweave.database.DatabaseHelper;
import com.haui.tripweave.database.ExpenseDAO;
import com.haui.tripweave.model.Expense;
import java.io.File;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** File I/O scope: trip report only; profile's full DB backup belongs to Module 1. */
final class ExpenseReportWriter {
    private ExpenseReportWriter() {}

    static String buildReport(DatabaseHelper helper,ExpenseDAO.TripRef trip,List<Expense> items){
        StringBuilder sb=new StringBuilder();
        sb.append("=== TRIPWEAVE - BÁO CÁO LỊCH TRÌNH & CHI TIÊU ===\n");
        sb.append("Chuyến đi: ").append(trip.name).append("\nĐiểm đến: ").append(trip.destination)
          .append("\nNgày: ").append(trip.startDate).append(" đến ").append(trip.endDate)
          .append("\nPhương tiện: ").append(trip.transport).append("\nSố người: ").append(trip.peopleCount)
          .append("\nNgân sách toàn chuyến: ").append(ExpenseAdapter.currency(trip.budget)).append("\n\n");
        sb.append("--- LỊCH TRÌNH ĐIỂM DỪNG ---\n");
        String sql="SELECT s.arrival_time, p.name, p.estimated_cost, s.note " +
                "FROM trip_stops s LEFT JOIN places p ON p.id=s.place_id " +
                "WHERE s.trip_id=? ORDER BY s.stop_order ASC";
        SQLiteDatabase db=helper.getReadableDatabase();
        try(Cursor c=db.rawQuery(sql,new String[]{Long.toString(trip.id)})){
            int n=0;
            while(c.moveToNext()){
                n++;
                sb.append(n).append(". [").append(c.getString(0)==null?"--:--":c.getString(0))
                  .append("] ").append(c.getString(1)==null?"Địa điểm chưa xác định":c.getString(1))
                  .append(" - vé dự kiến: ").append(ExpenseAdapter.currency(c.getLong(2))).append("\n");
            }
            if(n==0)sb.append("Chưa có điểm dừng.\n");
        }
        sb.append("\n--- CÁC KHOẢN CHI THỰC TẾ ---\n");
        long total=0;int pos=0;
        for(Expense e:items){
            sb.append(++pos).append(". [").append(e.category).append("] ").append(e.title)
              .append(" — ").append(ExpenseAdapter.currency(e.amount)).append(" (").append(e.spentDate).append(")");
            if(!e.note.isEmpty())sb.append(" | ").append(e.note);
            sb.append("\n");total+=e.amount;
        }
        if(items.isEmpty())sb.append("Chưa có khoản chi.\n");
        sb.append("\nTổng thực chi: ").append(ExpenseAdapter.currency(total));
        sb.append("\nChênh lệch (ngân sách - thực chi): ").append(ExpenseAdapter.currency(trip.budget-total));
        sb.append("\nLưu ý: Chi phí địa điểm là dữ liệu ước tính trong bản demo.\n");
        return sb.toString();
    }
    static File writePrivateFile(Context context,long tripId,String report)throws java.io.IOException {
        String name="hoa_don_trip_"+tripId+".txt";
        try(OutputStreamWriter out=new OutputStreamWriter(
                context.openFileOutput(name,Context.MODE_PRIVATE),StandardCharsets.UTF_8)){
            out.write(report);
        }
        return new File(context.getFilesDir(),name);
    }
}
