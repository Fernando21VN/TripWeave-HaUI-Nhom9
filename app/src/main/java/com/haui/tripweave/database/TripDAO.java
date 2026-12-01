package com.haui.tripweave.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.haui.tripweave.model.Trip;

import java.util.ArrayList;
import java.util.List;

/** CRUD for Module 3 using the existing shared trips schema. */
public class TripDAO {
    private final DatabaseHelper helper;

    public TripDAO(DatabaseHelper helper) {
        this.helper = helper;
    }

    public List<Trip> getAll() {
        List<Trip> result = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_TRIPS, null, null, null,
                null, null, "start_date DESC, id DESC")) {
            while (cursor.moveToNext()) result.add(readTrip(cursor));
        }
        return result;
    }

    public long insert(Trip trip) {
        return helper.getWritableDatabase().insertOrThrow(DatabaseHelper.TABLE_TRIPS, null,
                values(trip));
    }

    public boolean update(Trip trip) {
        return helper.getWritableDatabase().update(DatabaseHelper.TABLE_TRIPS, values(trip),
                "id=?", new String[]{Long.toString(trip.id)}) > 0;
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_TRIPS, "id=?",
                new String[]{Long.toString(id)}) > 0;
    }

    private static ContentValues values(Trip trip) {
        ContentValues values = new ContentValues();
        values.put("trip_name", trip.name);
        values.put("destination", trip.destination);
        values.put("start_date", trip.startDate);
        values.put("end_date", trip.endDate);
        values.put("budget", trip.budget);
        values.put("people_count", trip.peopleCount);
        values.put("transport", trip.transport);
        values.put("status", trip.status);
        values.put("note", trip.note);
        return values;
    }

    private static Trip readTrip(Cursor cursor) {
        return new Trip(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("trip_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("destination")),
                cursor.getString(cursor.getColumnIndexOrThrow("start_date")),
                cursor.getString(cursor.getColumnIndexOrThrow("end_date")),
                cursor.getLong(cursor.getColumnIndexOrThrow("budget")),
                cursor.getInt(cursor.getColumnIndexOrThrow("people_count")),
                cursor.getString(cursor.getColumnIndexOrThrow("transport")),
                cursor.getString(cursor.getColumnIndexOrThrow("status")),
                cursor.getString(cursor.getColumnIndexOrThrow("note")));
    }
}
