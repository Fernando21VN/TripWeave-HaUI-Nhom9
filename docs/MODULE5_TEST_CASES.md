# Module 5 - Test case tối thiểu (Lê Tiến Hưng)

| ID | Tình huống | Kết quả mong đợi |
|---|---|---|
| TC01 | Mở sổ chi tiêu khi có `trips` | Spinner liệt kê các chuyến đi từ DB |
| TC02 | Chuyển chuyến đi | Chỉ thấy expenses có `trip_id` tương ứng |
| TC03 | Thêm khoản chi 70.000đ | Có hàng mới, SUM tăng 70.000đ |
| TC04 | Sửa khoản chi thành 90.000đ | Bản ghi cập nhật, SUM tăng thêm 20.000đ |
| TC05 | Nhấn giữ xóa, chọn Hủy | Không mất bản ghi |
| TC06 | Nhấn giữ xóa, chọn Xóa | Bản ghi biến mất, SUM giảm tương ứng |
| TC07 | Nhập 0/số âm/trống tên | Báo lỗi, không insert dữ liệu |
| TC08 | Tổng chi đạt >= 80% ngân sách | Thanh ngân sách đổi sang vàng |
| TC09 | Tổng chi >= 100% ngân sách | Thanh ngân sách đổi đỏ/cảnh báo vượt khi >100% |
| TC10 | Xuất TXT, chọn thư mục | File tồn tại ở nơi đã chọn và mở được UTF-8 |
| TC11 | Chia sẻ | Android Sharesheet hiển thị và có text báo cáo |
| TC12 | Tạo trip mới ở module của Vinh, mở lại sổ chi | Spinner hiện trip mới, không cần sửa code Module 5 |
| TC13 | Thêm trip_stop ở module của Huy rồi xuất TXT | Báo cáo chứa điểm dừng JOIN places |
| TC14 | Đóng app, mở lại | Các khoản chi còn trong SQLite |
| TC15 | Xóa trip cha | FK ON DELETE CASCADE xóa expenses của trip đó |

## SQL kiểm tra trực tiếp trong Database Inspector của Android Studio

```sql
SELECT id, trip_name, budget FROM trips ORDER BY id DESC;
SELECT id, trip_id, title, category, amount, spent_date, note FROM expenses ORDER BY id DESC;
SELECT trip_id, SUM(amount) AS total_spent FROM expenses GROUP BY trip_id;
SELECT e.id, t.trip_name, e.title, e.amount FROM expenses e JOIN trips t ON e.trip_id=t.id ORDER BY e.id DESC;
PRAGMA foreign_key_check;
```

**Đối chiếu bộ dữ liệu mẫu file `.db`:** chuyến đi ID 1 có 5 khoản, tổng là **615.000đ**; ngân sách `trips.budget` là **600.000đ**, do đó ban đầu sẽ hiện vượt 15.000đ. Đây là dữ liệu demo, không phải giá thực tế.
