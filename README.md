# TripWeave — Nhóm 9 HaUI — Android Java + SQLite

Bản **rút gọn** theo `tripweave_crud_demo_android_java_sqlite_nh_m_9.html` và `tripweave_sqlite_demo.zip` do nhóm cung cấp. **Không** phải bản Flutter/Quarkus cũ.

## Phạm vi gói mã

- ✅ Module 5 — **Lê Tiến Hưng**: `ExpenseActivity`, `ExpenseDAO`, `Expense`, `ExpenseAdapter`, `ExpenseReportWriter`, `ExpenseContract` và ba layout XML.
- ✅ CRUD bảng `expenses`, chọn chuyến từ `trips`, cộng tổng chi, so sánh với `budget`, ProgressBar ba mức, thêm/sửa/xóa, xuất TXT ra bộ nhớ trong **và** chọn nơi lưu TXT, chia sẻ văn bản bằng Intent `ACTION_SEND`.
- ✅ Màn hình `MainActivity` **tạm** để mở Module 5, dữ liệu mẫu SQLite của nhóm (3 trips, 12 places, 8 expenses) và `DatabaseHelper` đúng file ZIP.
- ⬜ Các module 1, 2, 3, 4 chưa được lập trình đầy đủ trong gói. Nhóm khác sẽ bổ sung.

### LƯU Ý: cách chạy trong Android Studio

Gói này có mã nguồn Android Studio và file Gradle cấu hình, nhưng **không có `gradle-wrapper.jar`/`gradlew.bat`**. Cách chắc chắn nhất trên Windows:

1. Android Studio → **New Project** → chọn template **Empty Views Activity** (Java + XML, không phải Empty Activity Compose). Nếu IDE chỉ hiển thị các template mới, chọn một template hỗ trợ **Java** và **Views**.
2. Name: `TripWeaveNhom9`; **Package**: `com.haui.tripweave`; **Language**: `Java`; **Minimum SDK**: API 24 trở lên.
3. Để Android Studio tạo các file Gradle và Gradle Wrapper mặc định. Kiểm tra file root có `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`.
4. Đóng IDE hoặc làm việc trong cửa sổ Project, **copy từ ZIP này vào project vừa tạo**:
   - toàn bộ `app/src/main/java/com/haui/tripweave/`
   - toàn bộ `app/src/main/res/layout/`
   - toàn bộ `app/src/main/res/drawable/`
   - toàn bộ `app/src/main/res/values/`
   - `app/src/main/assets/tripweave_demo.db`
   - `app/src/main/AndroidManifest.xml`
5. Giữ `build.gradle`/`settings.gradle`/`gradlew*` **do Android Studio tạo**, không cần ghi đè bằng bản trong ZIP. Chỉnh Java compile options = Java 17 nếu cần; `minSdk` >= 24.
6. **Sync Project with Gradle Files** → chọn emulator Android hoặc điện thoại đã bật USB debugging → Run ▶.
7. Mở `Module 5 • Sổ chi tiêu`, chọn chuyến trong Spinner, thử thao tác CRUD và xuất TXT.

Vì hiện không có Android SDK/Gradle trong môi trường tạo gói, mã được kiểm tra cấu trúc và logic dữ liệu nhưng **chưa biên dịch/chạy trên Android Studio thực tế**. Nếu Android Studio thông báo lỗi về tên layout, package hay Gradle, giữ project do IDE tạo và chỉ đưa mã module vào.

## Cách dùng chung với repo chính của nhóm

**Chỉ một người sở hữu `DatabaseHelper.java`**: Nguyễn Xuân Trường. Trong dự án chung, **không sao chép trùng** `DatabaseHelper.java`, `MainActivity.java`, `DatabaseInstaller.java`, file `.db` và `AndroidManifest.xml` từ gói này nếu nhóm đã có các file đó.

Chỉ đưa lên nhánh `feature/expenses-hung` các file:

```
app/src/main/java/com/haui/tripweave/model/Expense.java
app/src/main/java/com/haui/tripweave/database/ExpenseDAO.java
app/src/main/java/com/haui/tripweave/ui/expenses/ExpenseActivity.java
app/src/main/java/com/haui/tripweave/ui/expenses/ExpenseAdapter.java
app/src/main/java/com/haui/tripweave/ui/expenses/ExpenseContract.java
app/src/main/java/com/haui/tripweave/ui/expenses/ExpenseReportWriter.java
app/src/main/res/layout/activity_expense.xml
app/src/main/res/layout/dialog_expense.xml
app/src/main/res/layout/row_expense.xml
```

`ExpenseActivity` dùng `@color/green`, `@color/green_dark`, `@color/bg`, `@color/text`, `@color/white`, `@color/muted`, `@color/line`. Gộp những tên màu đó vào `res/values/colors.xml` của nhóm (nếu chưa có), **không ghi đè file màu của người khác**. `row_expense.xml` tham chiếu `@drawable/bg_card`; có thể dùng file `app/src/main/res/drawable/bg_card.xml` trong gói.

Thêm vào **bên trong** `<application>` trong manifest của nhóm:

```xml
<activity android:name=".ui.expenses.ExpenseActivity" android:exported="false" />
```

Từ `TripListActivity` của bạn Đào Quang Vinh, truyền ID chuyến đi qua Explicit Intent:

```java
Intent intent = new Intent(this, ExpenseActivity.class);
intent.putExtra(ExpenseContract.EXTRA_TRIP_ID, (long) trip.getId());
startActivity(intent);
```

Các import cần thêm:

```java
import android.content.Intent;
import com.haui.tripweave.ui.expenses.ExpenseActivity;
import com.haui.tripweave.ui.expenses.ExpenseContract;
```

Nếu nhóm muốn mở sổ chi tiêu từ Bottom Navigation mà chưa chọn trip, chỉ cần:

```java
startActivity(new Intent(this, ExpenseActivity.class));
```

Module 5 tự tải danh sách chuyến từ `trips` vào Spinner. Nếu không có chuyến nào, trang báo chưa có dữ liệu; hãy thêm chuyến ở Module 3.

**Thống nhất các bảng và trường** đúng ZIP: `expenses(id, trip_id, title, category, amount, spent_date, note)`; `trips(id, trip_name, destination, start_date, end_date, budget, people_count, transport, status, note)`; `trip_stops`; `places`. SQLite dùng khóa ngoại `expenses.trip_id -> trips.id` và `ON DELETE CASCADE`.

> Hai nguồn trong ZIP hơi khác nhau: `tripweave_demo.db` chứa 3 chuyến/12 địa điểm/8 chi tiêu; `DatabaseHelper.java` lại seed 2 chuyến/7 địa điểm/5 chi tiêu. Gói starter **copy file .db mẫu** để chạy đồng nhất và đã đặt `PRAGMA user_version=1` cho đúng `DATABASE_VERSION=1`. Khi nhóm ghép code, lựa chọn **một** nguồn khởi tạo dữ liệu duy nhất để tránh dữ liệu lệch nhau. Không tự sửa schema để “cho giống HTML” khi cả nhóm chưa thống nhất.

## Cấu trúc Git đề xuất

- Repo: `TripWeave-HaUI-Nhom9`, một project Android duy nhất; branch chính `main`.
- Nhánh: `feature/profile-database`, `feature/places`, `feature/trips`, `feature/stops`, `feature/expenses-hung`.
- Mỗi thành viên chỉ chạm vào thư mục/module mình sở hữu; schema và `MainActivity` chỉ đổi qua PR được nhóm xét.
- Mỗi PR phải kèm ảnh màn hình, mô tả thao tác đã thử, có build/Sync thành công trên máy người lập trình.

### Git cho Hưng (PowerShell trong thư mục project)

```powershell
# clone URL thật từ GitHub của nhóm; không thay bằng repo của thành viên khác
 git clone https://github.com/OWNER/TripWeave-HaUI-Nhom9.git
 cd TripWeave-HaUI-Nhom9
 git switch main
 git pull origin main
 git switch -c feature/expenses-hung

# Sau khi thêm file Module 5 từ ZIP
 git status
 git add app/src/main/java/com/haui/tripweave/model/Expense.java
 git add app/src/main/java/com/haui/tripweave/database/ExpenseDAO.java
 git add app/src/main/java/com/haui/tripweave/ui/expenses
 git add app/src/main/res/layout/activity_expense.xml app/src/main/res/layout/dialog_expense.xml app/src/main/res/layout/row_expense.xml
 git commit -m "feat(expenses): add SQLite CRUD, budget, TXT export and share"
 git push -u origin feature/expenses-hung
```

Sau `push`, mở GitHub → Compare & pull request → base=`main`, compare=`feature/expenses-hung` → Create pull request. Không `git push -f` lên `main`.

Để cập nhật nhánh của bạn khi người khác vừa merge code:

```powershell
 git switch main
 git pull origin main
 git switch feature/expenses-hung
 git merge main
```

Nếu đang có sửa đổi chưa commit: commit phần đang làm trước, hoặc `git stash` rồi pull/merge. Giải quyết conflict bằng Android Studio/VCS → Merge, kiểm tra lại build và chạy CRUD trước khi push.

## Đầu vào / đầu ra Module 5

| Nguồn | Giao kèo |
|---|---|
| Module 3 → 5 | `Intent.putExtra("TRIP_ID", long)` |
| DB dùng chung → 5 | Bảng `trips` để đổ Spinner, đọc `budget` |
| Module 5 → DB chung | CRUD bảng `expenses`, `trip_id` là khóa ngoại |
| Module 4 → 5 | Báo cáo TXT đọc `trip_stops` JOIN `places` (nếu có điểm dừng) |
| Module 5 → ứng dụng ngoài | `Intent.ACTION_SEND` kiểu `text/plain` |
| Module 5 → bộ nhớ | `FileOutputStream` file nội bộ `hoa_don_trip_<ID>.txt` + SAF để xuất ra thư mục người dùng chọn |

## Kiểm thử nhanh

1. Chọn chuyến có các khoản chi mẫu; tổng chi phải bằng `SELECT SUM(amount) FROM expenses WHERE trip_id=?`.
2. Thêm khoản chi 70.000 đồng → danh sách và tổng tăng 70.000.
3. Chạm một khoản để sửa 70.000 → 90.000 → tổng tăng thêm 20.000.
4. Nhấn giữ và xác nhận xóa → danh sách/tổng giảm đúng giá trị.
5. Nhập số âm, 0, để trống tên → không được lưu; không phát sinh record.
6. Thử chuyến có ngân sách nhỏ hơn tổng chi → progress đỏ/cảnh báo vượt ngưỡng.
7. Bấm Xuất TXT → chọn Downloads/Document và mở file; file có tuyến từ `trip_stops` và từng khoản chi.
8. Bấm Chia sẻ → hệ thống mở Android Sharesheet; gửi văn bản sang ứng dụng đã cài.
9. Xóa chuyến ở Module 3 → các khoản chi tương ứng được xóa nhờ FK cascade, nếu DB bật foreign keys.
10. Tắt app, mở lại → dữ liệu mới vẫn còn trong SQLite.

## Không nằm trong phạm vi bản rút gọn

Đăng nhập/JWT, AI tạo lịch trình, GraphHopper định tuyến thật, backend Quarkus, dữ liệu đồng bộ đa thiết bị, đồng bộ Firebase, check-in GPS thật. Bản HTML là mô phỏng JavaScript để tham khảo **giao diện và quy trình**, không phải project Android trực tiếp.
