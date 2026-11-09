-- =========================================================
-- TRIPWEAVE SQLITE DEMO DATABASE DUMP (NHÓM 9 - HAUI)
-- 5 Bảng độc lập: user_profile, places, trips, trip_stops, expenses
-- =========================================================

BEGIN TRANSACTION;
CREATE TABLE android_metadata (locale TEXT DEFAULT 'vi_VN');
INSERT INTO "android_metadata" VALUES('vi_VN');
CREATE TABLE expenses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    trip_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    amount INTEGER NOT NULL,
    spent_date TEXT NOT NULL,
    note TEXT,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);
INSERT INTO "expenses" VALUES(1,1,'Đổ xăng xe máy khứ hồi Hà Nội - Ninh Bình','Xăng xe',75000,'2026-11-14','Chia bình quân mỗi xe 2 người');
INSERT INTO "expenses" VALUES(2,1,'Vé tham quan Cố đô Hoa Lư','Vé tham quan',20000,'2026-11-14','Vé người lớn niêm yết');
INSERT INTO "expenses" VALUES(3,1,'Vé đò Tràng An tuyến 3','Vé tham quan',250000,'2026-11-14','Gồm cả chuyến đò 3 tiếng');
INSERT INTO "expenses" VALUES(4,1,'Ăn trưa đặc sản Dê núi & Cơm cháy','Ăn uống',165000,'2026-11-14','Tổng hóa đơn 660k chia 4 người');
INSERT INTO "expenses" VALUES(5,1,'Vé vào cổng Hang Múa + Gửi xe','Vé tham quan',105000,'2026-11-14','Vé 100k + gửi xe chia đôi');
INSERT INTO "expenses" VALUES(6,3,'Vé xe limousine khứ hồi Hà Nội - Hạ Long','Di chuyển',450000,'2026-10-18','Đặt trước qua nhà xe');
INSERT INTO "expenses" VALUES(7,3,'Vé Bảo tàng Quảng Ninh','Vé tham quan',40000,'2026-10-18','Có thẻ sinh viên');
INSERT INTO "expenses" VALUES(8,3,'Ăn tối hải sản chợ đêm + Chả mực','Ăn uống',380000,'2026-10-18','Chia đều 4 thành viên');
CREATE TABLE places (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    province TEXT NOT NULL,
    category TEXT NOT NULL,
    estimated_cost INTEGER DEFAULT 0,
    visit_duration_min INTEGER DEFAULT 60,
    open_time TEXT,
    address TEXT,
    lat REAL,
    lng REAL,
    description TEXT
);
INSERT INTO "places" VALUES(1,'Khu du lịch sinh thái Tràng An','Ninh Bình','Thiên nhiên',250000,180,'07:00 - 16:00','Trường Yên, Hoa Lư, Ninh Bình',20.2506,105.9745,'Di sản văn hóa và thiên nhiên thế giới với hệ thống hang động xuyên thủy.');
INSERT INTO "places" VALUES(2,'Hang Múa (Đỉnh Ngọa Long)','Ninh Bình','Chụp ảnh',100000,120,'06:00 - 19:00','Khê Đầu Hạ, Ninh Xuân, Hoa Lư, Ninh Bình',20.2314,105.9369,'Điểm leo gần 500 bậc đá ngắm toàn cảnh Tam Cốc và cánh đồng lúa.');
INSERT INTO "places" VALUES(3,'Cố đô Hoa Lư','Ninh Bình','Văn hóa',20000,90,'07:00 - 17:00','Trường Yên, Hoa Lư, Ninh Bình',20.2847,105.9048,'Quần thể di tích lịch sử kinh đô đầu tiên của nhà nước phong kiến tập quyền Việt Nam.');
INSERT INTO "places" VALUES(4,'Chùa Bái Đính','Ninh Bình','Văn hóa',100000,150,'06:00 - 21:00','Gia Sinh, Gia Viễn, Ninh Bình',20.2736,105.8669,'Quần thể chùa lớn với nhiều kỷ lục châu Á và Việt Nam (chi phí vé xe điện + bảo tháp).');
INSERT INTO "places" VALUES(5,'Phố cổ Hoa Lư','Ninh Bình','Ẩm thực',0,90,'07:00 - 23:00','Núi Kỳ Lân, Tân Thành, TP. Ninh Bình',20.2581,105.9712,'Không gian văn hóa, ẩm thực và check-in lung linh về đêm (miễn phí vé vào cổng).');
INSERT INTO "places" VALUES(6,'Nhà hàng Dê Chính Thư','Ninh Bình','Ẩm thực',180000,75,'09:00 - 22:00','Khê Thượng, Ninh Xuân, Hoa Lư, Ninh Bình',20.2462,105.941,'Thưởng thức đặc sản cơm cháy sốt dê và thịt dê núi Ninh Bình.');
INSERT INTO "places" VALUES(7,'Tuyệt Tịnh Cốc (Động Am Tiên)','Ninh Bình','Thiên nhiên',50000,75,'07:00 - 17:30','Trường Yên, Hoa Lư, Ninh Bình',20.2683,105.9189,'Hồ nước trong xanh nằm lọt thỏm giữa bốn bề núi đá vôi hùng vĩ.');
INSERT INTO "places" VALUES(8,'Hoàng thành Thăng Long','Hà Nội','Văn hóa',70000,120,'08:00 - 17:00','19C Hoàng Diệu, Ba Đình, Hà Nội',21.0352,105.8403,'Di sản văn hóa thế giới gắn liền với lịch sử kinh thành Thăng Long.');
INSERT INTO "places" VALUES(9,'Làng cổ Đường Lâm','Hà Nội','Văn hóa',20000,150,'07:00 - 18:00','Sơn Tây, Hà Nội',21.1558,105.4622,'Ngôi làng cổ đá ong đặc trưng của vùng đồng bằng Bắc Bộ.');
INSERT INTO "places" VALUES(10,'Vườn Quốc gia Ba Vì','Hà Nội','Thiên nhiên',60000,180,'06:00 - 19:00','Tản Lĩnh, Ba Vì, Hà Nội',21.0811,105.3675,'Khu rừng nguyên sinh mát mẻ, nhà thờ đổ và đồi thông thích hợp dã ngoại.');
INSERT INTO "places" VALUES(11,'Bảo tàng Quảng Ninh','Quảng Ninh','Chụp ảnh',40000,90,'08:00 - 17:00','Trần Quốc Nghiễn, Hồng Gai, Hạ Long, Quảng Ninh',20.9505,107.0942,'Kiến trúc kính đen độc đáo bên bờ vịnh Hạ Long.');
INSERT INTO "places" VALUES(12,'Chợ đêm Hạ Long & Phố Ẩm thực','Quảng Ninh','Ẩm thực',150000,120,'17:00 - 23:30','Bãi Cháy, Hạ Long, Quảng Ninh',20.9559,107.0468,'Thiên đường hải sản, chả mực giã tay và sữa chua trân châu Hạ Long.');
CREATE TABLE trip_stops (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    trip_id INTEGER NOT NULL,
    place_id INTEGER NOT NULL,
    stop_order INTEGER NOT NULL,
    arrival_time TEXT,
    departure_time TEXT,
    note TEXT,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE,
    FOREIGN KEY (place_id) REFERENCES places(id) ON DELETE CASCADE
);
INSERT INTO "trip_stops" VALUES(1,1,3,1,'08:00','09:30','Ghé thăm đền vua Đinh - vua Lê đầu giờ sáng');
INSERT INTO "trip_stops" VALUES(2,1,1,2,'09:45','12:30','Đi thuyền tuyến 3 Tràng An');
INSERT INTO "trip_stops" VALUES(3,1,6,3,'12:45','14:00','Ăn trưa cơm cháy dê núi và nghỉ ngơi');
INSERT INTO "trip_stops" VALUES(4,1,2,4,'14:30','16:30','Leo đỉnh Ngọa Long chụp ảnh hoàng hôn');
INSERT INTO "trip_stops" VALUES(5,1,5,5,'17:00','19:00','Dạo phố cổ Hoa Lư ăn vặt trước khi về Hà Nội');
INSERT INTO "trip_stops" VALUES(6,2,9,1,'08:00','10:30','Thuê xe đạp dạo làng cổ Đường Lâm');
INSERT INTO "trip_stops" VALUES(7,2,10,2,'11:30','16:00','Cắm trại và chụp ảnh tại rừng thông Ba Vì');
INSERT INTO "trip_stops" VALUES(8,3,11,1,'09:30','11:00','Check-in Bảo tàng Quảng Ninh');
INSERT INTO "trip_stops" VALUES(9,3,12,2,'19:00','21:30','Thưởng thức hải sản và sữa chua Hạ Long');
CREATE TABLE trips (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    trip_name TEXT NOT NULL,
    destination TEXT NOT NULL,
    start_date TEXT NOT NULL,
    end_date TEXT NOT NULL,
    budget INTEGER NOT NULL DEFAULT 0,
    people_count INTEGER DEFAULT 1,
    transport TEXT DEFAULT 'Xe máy',
    status TEXT DEFAULT 'Sắp đi',
    note TEXT
);
INSERT INTO "trips" VALUES(1,'Khám phá Ninh Bình 1 Ngày','Ninh Bình','2026-11-14','2026-11-14',600000,4,'Xe máy','Đang đi','Xuất phát từ ĐH Công nghiệp Hà Nội lúc 06:30 sáng');
INSERT INTO "trips" VALUES(2,'Dã ngoại Ba Vì - Đường Lâm cuối tuần','Hà Nội','2026-11-21','2026-11-21',350000,5,'Xe máy','Sắp đi','Chuẩn bị đồ ăn nhẹ và áo khoác mỏng');
INSERT INTO "trips" VALUES(3,'Foodtour Hạ Long 2N1Đ','Quảng Ninh','2026-10-18','2026-10-19',1200000,4,'Ô tô','Hoàn thành','Chuyến đi kỷ niệm của Nhóm 9');
CREATE TABLE user_profile (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    traveler_name TEXT NOT NULL,
    emergency_phone TEXT,
    default_transport TEXT DEFAULT 'Xe máy',
    travel_styles TEXT,
    updated_at TEXT
);
INSERT INTO "user_profile" VALUES(1,'Nhóm 9 - HaUI Traveler','0987654321','Xe máy','Thiên nhiên,Ẩm thực,Chụp ảnh,Tiết kiệm','2026-11-07 20:30');
DELETE FROM "sqlite_sequence";
INSERT INTO "sqlite_sequence" VALUES('user_profile',1);
INSERT INTO "sqlite_sequence" VALUES('places',12);
INSERT INTO "sqlite_sequence" VALUES('trips',3);
INSERT INTO "sqlite_sequence" VALUES('trip_stops',9);
INSERT INTO "sqlite_sequence" VALUES('expenses',8);
COMMIT;
