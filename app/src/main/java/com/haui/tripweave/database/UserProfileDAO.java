package com.haui.tripweave.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.haui.tripweave.model.UserProfile;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Module 1 - chỉ sở hữu bảng user_profile.
 * Ứng dụng offline không đăng nhập nên mỗi máy chỉ có MỘT hồ sơ (dòng đầu tiên của bảng).
 */
public final class UserProfileDAO {
    public static final String DEFAULT_TRANSPORT = "Xe máy";

    private static final String[] COLUMNS = {
            "id", "traveler_name", "emergency_phone", "default_transport", "travel_styles", "updated_at"};

    private final DatabaseHelper helper;

    public UserProfileDAO(DatabaseHelper helper) { this.helper = helper; }

    /** READ: lấy hồ sơ hiện tại, trả về null nếu bảng trống. */
    public UserProfile getProfile() {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_USER_PROFILE, COLUMNS,
                null, null, null, null, "id ASC", "1")) {
            if (!c.moveToFirst()) return null;
            return new UserProfile(c.getLong(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getString(5));
        }
    }

    /** CREATE: thêm hồ sơ mới, trả về id. */
    public long insert(UserProfile p) {
        validate(p);
        p.updatedAt = now();
        long id = helper.getWritableDatabase().insertOrThrow(DatabaseHelper.TABLE_USER_PROFILE, null, values(p));
        p.id = id;
        return id;
    }

    /** UPDATE: cập nhật hồ sơ theo id. */
    public boolean update(UserProfile p) {
        validate(p);
        p.updatedAt = now();
        int affected = helper.getWritableDatabase().update(DatabaseHelper.TABLE_USER_PROFILE, values(p),
                "id=?", new String[]{Long.toString(p.id)});
        return affected == 1;
    }

    /** Lưu hồ sơ: chưa có thì INSERT, đã có thì UPDATE. */
    public void save(UserProfile p) {
        if (p.id > 0 && update(p)) return;
        UserProfile existing = getProfile();
        if (existing != null) {
            p.id = existing.id;
            if (!update(p)) throw new IllegalStateException("Không cập nhật được hồ sơ");
        } else {
            insert(p);
        }
    }

    public static void validate(UserProfile p) {
        if (p.travelerName == null || p.travelerName.trim().isEmpty())
            throw new IllegalArgumentException("Họ tên không được để trống");
        if (p.travelerName.trim().length() > 60)
            throw new IllegalArgumentException("Họ tên tối đa 60 ký tự");
        if (p.emergencyPhone != null && !p.emergencyPhone.trim().isEmpty()
                && !isValidPhone(p.emergencyPhone))
            throw new IllegalArgumentException("Số điện thoại phải có 10 chữ số và bắt đầu bằng 0");
    }

    /** Chấp nhận dấu chấm/khoảng trắng/gạch ngang, ví dụ 0988.123.456 hoặc 0988 123 456. */
    public static boolean isValidPhone(String raw) {
        String digits = raw.replaceAll("[\\s.\\-]", "");
        return digits.matches("0\\d{9}");
    }

    private static ContentValues values(UserProfile p) {
        ContentValues v = new ContentValues();
        v.put("traveler_name", p.travelerName.trim());
        v.put("emergency_phone", p.emergencyPhone == null ? null : p.emergencyPhone.trim());
        v.put("default_transport", p.defaultTransport == null || p.defaultTransport.isEmpty()
                ? DEFAULT_TRANSPORT : p.defaultTransport);
        v.put("travel_styles", p.travelStyles);
        v.put("updated_at", p.updatedAt);
        return v;
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(new Date());
    }
}
