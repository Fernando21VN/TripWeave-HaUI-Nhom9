# Quy trình làm việc nhóm trên GitHub — TripWeave HaUI Nhóm 9

## Khởi tạo repo lần đầu

1. Một thành viên (khuyến nghị người phụ trách kiến trúc/DB) vào https://github.com/new.
2. Tên repo `TripWeave-HaUI-Nhom9`. Chọn Private, thêm README, tạo repo.
3. Settings → Collaborators → Add people → mời đủ bốn bạn còn lại. Mỗi người nhận lời mời.
4. Người phụ trách tích hợp (Trường) dùng Android Studio New Project → Empty Views Activity, Java, package `com.haui.tripweave`, thiết lập Gradle Wrapper rồi commit khung vào `main`.
5. Cố định contract dữ liệu bằng file `docs/DATABASE_CONTRACT.md`; chỉ DB owner mới thay đổi schema sau khi cả nhóm thống nhất.
6. Mọi người Clone repo một lần, tạo feature branch riêng trước khi code.

## Những điều cần tránh

- Không tạo 5 project Android và xóa/copy chồng `app/src/main` thủ công vào phút cuối.
- Không để hai người cùng sửa `AndroidManifest.xml`, `MainActivity.java`, `DatabaseHelper.java` mà không trao đổi.
- Không commit `local.properties`, `.gradle`, `build`, APK hoặc keystore.
- Không hardcode `trip_id=1` khi chạy thực tế; luôn nhận Intent hoặc chọn bằng Spinner.
- Không nhập SQLite `tripweave_demo.db` đè lên DB của app đang chạy, vì làm mất dữ liệu thử nghiệm.

## Khi cần ghép code

1. Module 3 merge trước và đảm bảo table `trips` có dữ liệu.
2. Module 2 và Module 4 dùng cùng khóa `places.id`, `trip_stops.trip_id`.
3. Module 5 đọc trực tiếp `trips` và ghi `expenses`, không phải phụ thuộc Activity nào khác.
4. Module 1 phụ trách `DatabaseHelper`, kiểm tra FK cascade và version.
5. Sau mỗi merge, chạy test smoke toàn hệ thống (tạo chuyến → thêm điểm → thêm chi → xuất file).

## Lỗi thường gặp

- `Permission to ... denied 403`: đang dùng sai tài khoản GitHub hoặc chưa được mời/accept collaborator; kiểm tra `git remote -v` và Windows Credential Manager/Git Credential Manager. Không dùng `push -f` để vượt lỗi.
- `remote origin already exists`: không add lại, dùng `git remote -v` rồi `git remote set-url origin <URL_DUNG>` khi chắc URL.
- `error: failed to push some refs`: `git fetch origin`, cập nhật nhánh rồi push; không ghi đè commit của bạn khác.
- `Cannot resolve symbol R`: kiểm tra XML lỗi, resource trùng, package và manifest, Sync Gradle.
- `no such table: expenses`: app đang dùng file DB khác, schema chưa được tạo hoặc sai tên database.
- `FOREIGN KEY constraint failed`: `trip_id` không tồn tại trong `trips`.
- Ứng dụng hiện data không giống file SQL: đã có DB từ lần chạy trước; chỉ Reset/Clear storage khi đã sao lưu dữ liệu test và được nhóm cho phép.
