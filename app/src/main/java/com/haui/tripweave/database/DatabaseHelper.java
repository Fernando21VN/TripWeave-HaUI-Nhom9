package com.haui.tripweave.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper cho Đồ án TripWeave - Nhóm 9 (HaUI)
 * Quản lý 5 bảng độc lập tương ứng 5 thành viên:
 * 1. user_profile (Nguyễn Xuân Trường)
 * 2. places       (Lê Đức Thắng)
 * 3. trips        (Đào Quang Vinh)
 * 4. trip_stops   (Nguyễn Hữu Huy)
 * 5. expenses     (Lê Tiến Hưng)
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "tripweave_demo.db";
    public static final int DATABASE_VERSION = 1;

    // Tên các bảng
    public static final String TABLE_USER_PROFILE = "user_profile";
    public static final String TABLE_PLACES = "places";
    public static final String TABLE_TRIPS = "trips";
    public static final String TABLE_TRIP_STOPS = "trip_stops";
    public static final String TABLE_EXPENSES = "expenses";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Bảng user_profile (Module 1)
        db.execSQL("CREATE TABLE " + TABLE_USER_PROFILE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "traveler_name TEXT NOT NULL, " +
                "emergency_phone TEXT, " +
                "default_transport TEXT DEFAULT 'Xe máy', " +
                "travel_styles TEXT, " +
                "updated_at TEXT)");

        // 2. Bảng places (Module 2)
        db.execSQL("CREATE TABLE " + TABLE_PLACES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "province TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "estimated_cost INTEGER DEFAULT 0, " +
                "visit_duration_min INTEGER DEFAULT 60, " +
                "open_time TEXT, " +
                "address TEXT, " +
                "lat REAL, " +
                "lng REAL, " +
                "description TEXT)");

        // 3. Bảng trips (Module 3)
        db.execSQL("CREATE TABLE " + TABLE_TRIPS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "trip_name TEXT NOT NULL, " +
                "destination TEXT NOT NULL, " +
                "start_date TEXT NOT NULL, " +
                "end_date TEXT NOT NULL, " +
                "budget INTEGER NOT NULL DEFAULT 0, " +
                "people_count INTEGER DEFAULT 1, " +
                "transport TEXT DEFAULT 'Xe máy', " +
                "status TEXT DEFAULT 'Sắp đi', " +
                "note TEXT)");

        // 4. Bảng trip_stops (Module 4)
        db.execSQL("CREATE TABLE " + TABLE_TRIP_STOPS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "trip_id INTEGER NOT NULL, " +
                "place_id INTEGER NOT NULL, " +
                "stop_order INTEGER NOT NULL, " +
                "arrival_time TEXT, " +
                "departure_time TEXT, " +
                "note TEXT, " +
                "FOREIGN KEY(trip_id) REFERENCES " + TABLE_TRIPS + "(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(place_id) REFERENCES " + TABLE_PLACES + "(id) ON DELETE CASCADE)");

        // 5. Bảng expenses (Module 5)
        db.execSQL("CREATE TABLE " + TABLE_EXPENSES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "trip_id INTEGER NOT NULL, " +
                "title TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "amount INTEGER NOT NULL, " +
                "spent_date TEXT NOT NULL, " +
                "note TEXT, " +
                "FOREIGN KEY(trip_id) REFERENCES " + TABLE_TRIPS + "(id) ON DELETE CASCADE)");

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // Seed user_profile
        db.execSQL("INSERT INTO user_profile (traveler_name, emergency_phone, default_transport, travel_styles, updated_at) " +
                "VALUES ('Nhóm 9 - HaUI Traveler', '0987654321', 'Xe máy', 'Thiên nhiên,Ẩm thực,Chụp ảnh,Tiết kiệm', '2026-11-07 20:30')");

        // Seed places
        db.execSQL("INSERT INTO places (name, province, category, estimated_cost, visit_duration_min, open_time, address, lat, lng, description) VALUES " +
                "('Khu du lịch sinh thái Tràng An', 'Ninh Bình', 'Thiên nhiên', 250000, 180, '07:00 - 16:00', 'Trường Yên, Hoa Lư, Ninh Bình', 20.2506, 105.9745, 'Di sản văn hóa và thiên nhiên thế giới với hệ thống hang động xuyên thủy.')," +
                "('Hang Múa (Đỉnh Ngọa Long)', 'Ninh Bình', 'Chụp ảnh', 100000, 120, '06:00 - 19:00', 'Khê Đầu Hạ, Ninh Xuân, Hoa Lư, Ninh Bình', 20.2314, 105.9369, 'Điểm leo gần 500 bậc đá ngắm toàn cảnh Tam Cốc.')," +
                "('Cố đô Hoa Lư', 'Ninh Bình', 'Văn hóa', 20000, 90, '07:00 - 17:00', 'Trường Yên, Hoa Lư, Ninh Bình', 20.2847, 105.9048, 'Kinh đô đầu tiên của nhà nước phong kiến tập quyền Việt Nam.')," +
                "('Chùa Bái Đính', 'Ninh Bình', 'Văn hóa', 100000, 150, '06:00 - 21:00', 'Gia Sinh, Gia Viễn, Ninh Bình', 20.2736, 105.8669, 'Quần thể chùa lớn với nhiều kỷ lục châu Á và Việt Nam.')," +
                "('Phố cổ Hoa Lư', 'Ninh Bình', 'Ẩm thực', 0, 90, '07:00 - 23:00', 'Núi Kỳ Lân, TP. Ninh Bình', 20.2581, 105.9712, 'Không gian văn hóa, ẩm thực và check-in lung linh về đêm.')," +
                "('Nhà hàng Dê Chính Thư', 'Ninh Bình', 'Ẩm thực', 180000, 75, '09:00 - 22:00', 'Hoa Lư, Ninh Bình', 20.2462, 105.9410, 'Đặc sản cơm cháy sốt dê và thịt dê núi Ninh Bình.')," +
                "('Vườn Quốc gia Ba Vì', 'Hà Nội', 'Thiên nhiên', 60000, 180, '06:00 - 19:00', 'Ba Vì, Hà Nội', 21.0811, 105.3675, 'Khu rừng nguyên sinh mát mẻ, nhà thờ đổ và đồi thông.')");

        // Seed trips
        db.execSQL("INSERT INTO trips (trip_name, destination, start_date, end_date, budget, people_count, transport, status, note) VALUES " +
                "('Khám phá Ninh Bình 1 Ngày', 'Ninh Bình', '2026-11-14', '2026-11-14', 600000, 4, 'Xe máy', 'Đang đi', 'Xuất phát từ ĐH Công nghiệp Hà Nội lúc 06:30 sáng')," +
                "('Dã ngoại Ba Vì cuối tuần', 'Hà Nội', '2026-11-21', '2026-11-21', 350000, 5, 'Xe máy', 'Sắp đi', 'Chuẩn bị đồ ăn nhẹ và áo khoác mỏng')");

        // Seed trip_stops
        db.execSQL("INSERT INTO trip_stops (trip_id, place_id, stop_order, arrival_time, departure_time, note) VALUES " +
                "(1, 3, 1, '08:00', '09:30', 'Ghé thăm đền vua Đinh - vua Lê đầu giờ sáng')," +
                "(1, 1, 2, '09:45', '12:30', 'Đi thuyền tuyến 3 Tràng An')," +
                "(1, 6, 3, '12:45', '14:00', 'Ăn trưa cơm cháy dê núi và nghỉ ngơi')," +
                "(1, 2, 4, '14:30', '16:30', 'Leo đỉnh Ngọa Long chụp ảnh hoàng hôn')," +
                "(1, 5, 5, '17:00', '19:00', 'Dạo phố cổ Hoa Lư ăn vặt trước khi về Hà Nội')");

        // Seed expenses
        db.execSQL("INSERT INTO expenses (trip_id, title, category, amount, spent_date, note) VALUES " +
                "(1, 'Đổ xăng xe máy khứ hồi Hà Nội - Ninh Bình', 'Xăng xe', 75000, '2026-11-14', 'Chia bình quân mỗi xe 2 người')," +
                "(1, 'Vé tham quan Cố đô Hoa Lư', 'Vé tham quan', 20000, '2026-11-14', 'Vé người lớn niêm yết')," +
                "(1, 'Vé đò Tràng An tuyến 3', 'Vé tham quan', 250000, '2026-11-14', 'Gồm cả chuyến đò 3 tiếng')," +
                "(1, 'Ăn trưa đặc sản Dê núi & Cơm cháy', 'Ăn uống', 165000, '2026-11-14', 'Tổng hóa đơn 660k chia 4 người')," +
                "(1, 'Vé vào cổng Hang Múa + Gửi xe', 'Vé tham quan', 105000, '2026-11-14', 'Vé 100k + gửi xe chia đôi')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIP_STOPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLACES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_PROFILE);
        onCreate(db);
    }
}
