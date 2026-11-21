package com.haui.tripweave.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.haui.tripweave.model.Place;

import java.util.ArrayList;
import java.util.List;

public class PlaceDAO {
    private final SQLiteDatabase db;

    public PlaceDAO(Context context) {
        DatabaseHelper helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    public long insertPlace(Place place) {
        ContentValues values = new ContentValues();
        values.put("name", place.getName());
        values.put("province", place.getProvince());
        values.put("category", place.getCategory());
        values.put("estimated_cost", place.getEstimatedCost());
        values.put("open_time", place.getOpenTime());
        values.put("address", place.getAddress());
        values.put("lat", place.getLat());
        values.put("lng", place.getLng());
        return db.insert(DatabaseHelper.TABLE_PLACES, null, values);
    }

    public int updatePlace(Place place) {
        ContentValues values = new ContentValues();
        values.put("name", place.getName());
        values.put("province", place.getProvince());
        values.put("category", place.getCategory());
        values.put("estimated_cost", place.getEstimatedCost());
        values.put("open_time", place.getOpenTime());
        values.put("address", place.getAddress());
        values.put("lat", place.getLat());
        values.put("lng", place.getLng());
        return db.update(DatabaseHelper.TABLE_PLACES, values, "id=?", new String[]{String.valueOf(place.getId())});
    }

    public int deletePlace(int id) {
        return db.delete(DatabaseHelper.TABLE_PLACES, "id=?", new String[]{String.valueOf(id)});
    }

    public List<Place> getAllPlaces() {
        List<Place> list = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PLACES, null, null, null, null, null, "id DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Place p = new Place();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                p.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                p.setProvince(cursor.getString(cursor.getColumnIndexOrThrow("province")));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                p.setEstimatedCost(cursor.getInt(cursor.getColumnIndexOrThrow("estimated_cost")));
                p.setOpenTime(cursor.getString(cursor.getColumnIndexOrThrow("open_time")));
                p.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
                p.setLat(cursor.getDouble(cursor.getColumnIndexOrThrow("lat")));
                p.setLng(cursor.getDouble(cursor.getColumnIndexOrThrow("lng")));
                list.add(p);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }
}
