package com.haui.tripweave.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.haui.tripweave.model.Expense;
import java.util.ArrayList;
import java.util.List;

/** Owns ONLY the expenses table; reads trips for the dropdown and budget. */
public final class ExpenseDAO {
    private final DatabaseHelper helper;
    public ExpenseDAO(DatabaseHelper helper) { this.helper = helper; }

    public static final class TripRef {
        public final long id, budget;
        public final int peopleCount;
        public final String name, destination, startDate, endDate, transport;
        public TripRef(long id, String name, String destination, long budget,
                       int peopleCount, String startDate, String endDate, String transport) {
            this.id=id; this.name=name; this.destination=destination; this.budget=budget;
            this.peopleCount=peopleCount; this.startDate=startDate; this.endDate=endDate; this.transport=transport;
        }
        @Override public String toString() { return name; }
    }

    public List<TripRef> getTrips() {
        List<TripRef> out = new ArrayList<>();
        SQLiteDatabase db=helper.getReadableDatabase();
        try (Cursor c=db.query(DatabaseHelper.TABLE_TRIPS,
                new String[]{"id","trip_name","destination","budget","people_count","start_date","end_date","transport"},
                null,null,null,null,"id DESC")) {
            while(c.moveToNext()) out.add(new TripRef(c.getLong(0),c.getString(1),c.getString(2),c.getLong(3),
                    c.getInt(4),c.getString(5),c.getString(6),c.getString(7)));
        }
        return out;
    }
    public List<Expense> getByTrip(long tripId) {
        List<Expense> out = new ArrayList<>();
        SQLiteDatabase db=helper.getReadableDatabase();
        try (Cursor c=db.query(DatabaseHelper.TABLE_EXPENSES,
                new String[]{"id","trip_id","title","category","amount","spent_date","note"},
                "trip_id=?",new String[]{Long.toString(tripId)},null,null,"spent_date DESC, id DESC")) {
            while(c.moveToNext()) out.add(new Expense(c.getLong(0),c.getLong(1),c.getString(2),
                    c.getString(3),c.getLong(4),c.getString(5),c.getString(6)));
        }
        return out;
    }
    public long getTotalSpent(long tripId) {
        SQLiteDatabase db=helper.getReadableDatabase();
        try(Cursor c=db.rawQuery("SELECT COALESCE(SUM(amount),0) FROM expenses WHERE trip_id=?",
                new String[]{Long.toString(tripId)})) {
            return c.moveToFirst()?c.getLong(0):0;
        }
    }
    public long insert(Expense e) {
        validate(e);
        SQLiteDatabase db=helper.getWritableDatabase();
        ContentValues values=values(e);
        long id=db.insertOrThrow(DatabaseHelper.TABLE_EXPENSES,null,values);
        return id;
    }
    public boolean update(Expense e) {
        validate(e);
        int affected=helper.getWritableDatabase().update(DatabaseHelper.TABLE_EXPENSES,values(e),
                "id=? AND trip_id=?",new String[]{Long.toString(e.id),Long.toString(e.tripId)});
        return affected==1;
    }
    public boolean delete(long id,long tripId) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_EXPENSES,"id=? AND trip_id=?",
                new String[]{Long.toString(id),Long.toString(tripId)})==1;
    }
    private static ContentValues values(Expense e) {
        ContentValues v=new ContentValues();
        v.put("trip_id",e.tripId);v.put("title",e.title.trim());v.put("category",e.category);
        v.put("amount",e.amount);v.put("spent_date",e.spentDate);v.put("note",e.note);
        return v;
    }
    private static void validate(Expense e) {
        if(e.tripId<=0) throw new IllegalArgumentException("Cần chọn chuyến đi");
        if(e.title==null||e.title.trim().isEmpty()) throw new IllegalArgumentException("Tên khoản chi không được trống");
        if(e.amount<=0) throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        if(e.spentDate==null||!e.spentDate.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Ngày phải có định dạng yyyy-MM-dd");
    }
}
