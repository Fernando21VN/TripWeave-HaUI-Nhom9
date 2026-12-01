package com.haui.tripweave.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.haui.tripweave.model.Trip;
import java.util.ArrayList;
import java.util.List;

public class TripDAO {
    private final SQLiteDatabase db;

    public TripDAO(Context context) {
        DatabaseHelper helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    public long insertTrip(Trip trip) {
        ContentValues values = new ContentValues();
        values.put("trip_name", trip.getName());
        values.put("destination", trip.getDestination());
        values.put("start_date", trip.getStartDate());
        values.put("end_date", trip.getEndDate());
        values.put("budget", trip.getBudget());
        values.put("people_count", trip.getPeopleCount());
        values.put("transport", trip.getTransport());
        values.put("status", trip.getStatus());
        values.put("note", trip.getNote());
        return db.insert(DatabaseHelper.TABLE_TRIPS, null, values);
    }

    public int updateTrip(Trip trip) {
        ContentValues values = new ContentValues();
        values.put("trip_name", trip.getName());
        values.put("destination", trip.getDestination());
        values.put("start_date", trip.getStartDate());
        values.put("end_date", trip.getEndDate());
        values.put("budget", trip.getBudget());
        values.put("people_count", trip.getPeopleCount());
        values.put("transport", trip.getTransport());
        values.put("status", trip.getStatus());
        values.put("note", trip.getNote());
        return db.update(DatabaseHelper.TABLE_TRIPS, values, "id=?", new String[]{String.valueOf(trip.getId())});
    }

    public int deleteTrip(int id) {
        return db.delete(DatabaseHelper.TABLE_TRIPS, "id=?", new String[]{String.valueOf(id)});
    }

    public List<Trip> getAllTrips() {
        List<Trip> list = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TRIPS, null, null, null, null, null, "id DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Trip t = new Trip();
                t.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                t.setName(cursor.getString(cursor.getColumnIndexOrThrow("trip_name")));
                t.setDestination(cursor.getString(cursor.getColumnIndexOrThrow("destination")));
                t.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow("start_date")));
                t.setEndDate(cursor.getString(cursor.getColumnIndexOrThrow("end_date")));
                t.setBudget(cursor.getLong(cursor.getColumnIndexOrThrow("budget")));
                t.setPeopleCount(cursor.getInt(cursor.getColumnIndexOrThrow("people_count")));
                t.setTransport(cursor.getString(cursor.getColumnIndexOrThrow("transport")));
                t.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                t.setNote(cursor.getString(cursor.getColumnIndexOrThrow("note")));
                list.add(t);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }
}
