package com.haui.tripweave.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.haui.tripweave.model.Stop;

import java.util.ArrayList;
import java.util.List;

/**
 * StopDAO - Module 4 (Nguyễn Hữu Huy).
 * Chỉ thêm / sửa / xóa trên bảng trip_stops.
 * Với bảng trips và places thì chỉ ĐỌC (SELECT).
 */
public class StopDAO {

    private final DatabaseHelper helper;

    public StopDAO(DatabaseHelper helper) {
        this.helper = helper;
    }

    // ====== 2 class nhỏ để đổ dữ liệu vào Spinner ======

    public static class TripRef {
        public long id;
        public String name;
        public String destination;
        public long budget;

        @Override
        public String toString() {          // Spinner sẽ hiển thị chuỗi này
            return "🎒 " + name + " (" + destination + ")";
        }
    }

    public static class PlaceRef {
        public long id;
        public String name;
        public String province;

        @Override
        public String toString() {
            return name + " (" + province + ")";
        }
    }

    // ====== READ: danh sách chuyến đi (cho Spinner chọn chuyến) ======
    public List<TripRef> getTrips() {
        List<TripRef> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, trip_name, destination, budget FROM trips ORDER BY id DESC", null);
        while (c.moveToNext()) {
            TripRef t = new TripRef();
            t.id = c.getLong(0);
            t.name = c.getString(1);
            t.destination = c.getString(2);
            t.budget = c.getLong(3);
            list.add(t);
        }
        c.close();
        return list;
    }

    // ====== READ: kho địa điểm (cho Spinner trong hộp thoại thêm/sửa) ======
    public List<PlaceRef> getPlaces() {
        List<PlaceRef> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, name, province FROM places ORDER BY province, name", null);
        while (c.moveToNext()) {
            PlaceRef p = new PlaceRef();
            p.id = c.getLong(0);
            p.name = c.getString(1);
            p.province = c.getString(2);
            list.add(p);
        }
        c.close();
        return list;
    }

    // ====== READ: các điểm dừng của 1 chuyến đi - TRUY VẤN JOIN ======
    public List<Stop> getStopsByTrip(long tripId) {
        List<Stop> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        String sql = "SELECT s.id, s.trip_id, s.place_id, s.stop_order, s.arrival_time, s.note, "
                + "p.name, p.category, p.estimated_cost, p.lat, p.lng "
                + "FROM trip_stops s "
                + "INNER JOIN places p ON s.place_id = p.id "
                + "WHERE s.trip_id = ? "
                + "ORDER BY s.stop_order ASC";

        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(tripId)});
        while (c.moveToNext()) {
            Stop s = new Stop();
            s.id = c.getLong(0);
            s.tripId = c.getLong(1);
            s.placeId = c.getLong(2);
            s.stopOrder = c.getInt(3);
            s.arrivalTime = c.getString(4);
            s.note = c.getString(5);
            s.placeName = c.getString(6);
            s.category = c.getString(7);
            s.estimatedCost = c.getLong(8);
            s.lat = c.getDouble(9);
            s.lng = c.getDouble(10);
            list.add(s);
        }
        c.close();
        return list;
    }

    // ====== READ: tổng giá vé dự kiến của chuyến đi (SUM + JOIN) ======
    public long getTotalTicket(long tripId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COALESCE(SUM(p.estimated_cost), 0) "
                        + "FROM trip_stops s INNER JOIN places p ON s.place_id = p.id "
                        + "WHERE s.trip_id = ?",
                new String[]{String.valueOf(tripId)});
        long total = 0;
        if (c.moveToFirst()) {
            total = c.getLong(0);
        }
        c.close();
        return total;
    }

    // ====== CREATE: thêm điểm dừng mới (tự xếp xuống cuối lịch trình) ======
    // Trả về id mới, hoặc -1 nếu lỗi
    public long insert(long tripId, long placeId, String arrivalTime, String note) {
        SQLiteDatabase db = helper.getWritableDatabase();

        // Thứ tự mới = thứ tự lớn nhất hiện có + 1
        int nextOrder = 1;
        Cursor c = db.rawQuery(
                "SELECT COALESCE(MAX(stop_order), 0) + 1 FROM trip_stops WHERE trip_id = ?",
                new String[]{String.valueOf(tripId)});
        if (c.moveToFirst()) {
            nextOrder = c.getInt(0);
        }
        c.close();

        ContentValues values = new ContentValues();
        values.put("trip_id", tripId);
        values.put("place_id", placeId);
        values.put("stop_order", nextOrder);
        values.put("arrival_time", arrivalTime);
        values.put("note", note);
        return db.insert("trip_stops", null, values);
    }

    // ====== UPDATE: sửa địa điểm / giờ đến / ghi chú ======
    public boolean update(long id, long placeId, String arrivalTime, String note) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("place_id", placeId);
        values.put("arrival_time", arrivalTime);
        values.put("note", note);
        int rows = db.update("trip_stops", values, "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // ====== UPDATE: đổi thứ tự 2 điểm dừng (Đẩy lên / Đẩy xuống) ======
    public void swapOrder(Stop a, Stop b) {
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues va = new ContentValues();
        va.put("stop_order", b.stopOrder);
        db.update("trip_stops", va, "id = ?", new String[]{String.valueOf(a.id)});

        ContentValues vb = new ContentValues();
        vb.put("stop_order", a.stopOrder);
        db.update("trip_stops", vb, "id = ?", new String[]{String.valueOf(b.id)});
    }

    // ====== DELETE: xóa điểm dừng ======
    public boolean delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int rows = db.delete("trip_stops", "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}