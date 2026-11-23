package com.haui.tripweave.model;

public class Stop {
    // ----- Cột của bảng trip_stops -----
    public long id;
    public long tripId;
    public long placeId;
    public int stopOrder;        // thứ tự ghé: 1, 2, 3...
    public String arrivalTime;   // giờ đến, dạng "08:30"
    public String note;          // ghi chú hoạt động

    // ----- Cột lấy thêm từ bảng places (nhờ JOIN) -----
    public String placeName;
    public String category;
    public long estimatedCost;   // giá vé dự kiến
    public double lat;
    public double lng;

    public Stop() {
    }
}
