# Hướng dẫn tạo GitHub repository và chia việc nhóm 9

## A. Tạo repository trên web
1. Đăng nhập https://github.com.
2. Vào https://github.com/new.
3. Owner: tài khoản quản lý dự án; Repository name: `TripWeave-HaUI-Nhom9`; Visibility: Private.
4. Chọn thêm README để khởi tạo nhánh `main`, rồi nhấn Create repository.
5. Vào `Settings → Collaborators → Add people`, nhập username của 4 thành viên và gửi lời mời. Mỗi người nhấn Accept invitation.
6. Tạo project Android Studio **chỉ một lần** trong repo chung; không tạo 5 app độc lập.

## B. Trường hợp bạn là người tạo repo và khởi tạo project
1. Trên Windows: mở PowerShell ở folder dự án và chạy:

```powershell
git clone https://github.com/OWNER/TripWeave-HaUI-Nhom9.git
cd TripWeave-HaUI-Nhom9
```

2. Android Studio → File → New → New Project → Empty Views Activity, Java, package `com.haui.tripweave`, location: thư mục repo vừa clone.
3. Bảo đảm Android Studio tạo `gradlew.bat`, `gradle/wrapper`, `app/`, `settings.gradle`. 
4. Ghi `.gitignore` cho `/local.properties`, `.gradle/`, `**/build/`, `*.jks`.
5. `git add . && git commit -m "chore: initialize Android Java project" && git push origin main`.
6. Trưởng nhóm thông báo mọi người clone repo này rồi tạo branch riêng.

## C. Trường hợp repo chính đã có project Android Studio
KHÔNG tạo repo mới! Clone project đã có:

```powershell
git clone https://github.com/OWNER/TripWeave-HaUI-Nhom9.git
cd TripWeave-HaUI-Nhom9
git switch main
git pull origin main
git switch -c feature/expenses-hung
```

Android Studio → File → Open → chọn thư mục `TripWeave-HaUI-Nhom9` vừa clone.

## D. Ghép code Module 5
1. Chỉ copy Java class và XML trong ZIP `TripWeave_Module5_DropIn.zip`, KHÔNG đè `DatabaseHelper.java` của Trường.
2. Thêm `ExpenseActivity` vào `AndroidManifest.xml` (bên trong `<application>`).
3. Thêm màu vào `res/values/colors.xml` nếu chưa có, tránh trùng tên resource.
4. Từ màn hình chuyến đi của Vinh:

```java
Intent intent = new Intent(this, ExpenseActivity.class);
intent.putExtra(ExpenseContract.EXTRA_TRIP_ID, (long) trip.getId());
startActivity(intent);
```

5. Nhấn Sync Gradle, Run, thử đủ CRUD, xuất file và chia sẻ.
6. `git status` → `git add` những file bạn làm → commit → push → Pull Request về `main`.

## E. Chu trình làm việc mỗi ngày

```powershell
# Cập nhật nhánh của mình từ main (sau khi commit công việc đang làm)
git switch main
git pull origin main
git switch feature/expenses-hung
git merge main
# code, chạy thử rồi commit
git add app/src/main/java/com/haui/tripweave/model/Expense.java app/src/main/java/com/haui/tripweave/database/ExpenseDAO.java
git add app/src/main/java/com/haui/tripweave/ui/expenses
git add app/src/main/res/layout/activity_expense.xml app/src/main/res/layout/dialog_expense.xml app/src/main/res/layout/row_expense.xml
git commit -m "feat(expenses): implement CRUD and report"
git push -u origin feature/expenses-hung
```

## F. Cách kiểm tra phối hợp
- MainActivity không giữ code logic của module khác, chỉ điều hướng.
- `TRIP_ID` là `long`; chỉ một `DatabaseHelper` dùng chung; tên bảng và cột cố định.
- Có chuyến đi mới từ Vinh: vào Spinner Module 5 phải thấy.
- Có điểm dừng mới từ Huy: xuất TXT phải liệt kê đúng tên, đúng thứ tự.
- Xóa chuyến đi: expense con được xóa theo `ON DELETE CASCADE`.
- Kiểm thử mở lại app: dữ liệu nằm trong SQLite, không mất sau khi tắt.
