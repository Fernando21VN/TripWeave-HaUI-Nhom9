# Module 1 — Hồ sơ du khách (Nguyễn Xuân Trường)

Bảng: `user_profile(id, traveler_name, emergency_phone, default_transport, travel_styles, updated_at)` — **không đổi schema**, dùng đúng bảng đã có trong `DatabaseHelper`.

## Chức năng

Một màn hình gồm thẻ tóm tắt hồ sơ (avatar chữ viết tắt, họ tên, SĐT, phương tiện) và form với **một nút "Cập nhật hồ sơ"**.

| | Thao tác | Ở đâu |
|---|---|---|
| R | Mở màn hình → đọc dòng đầu của `user_profile`, hiện thẻ hồ sơ + form | `UserProfileDAO.getProfile` |
| C | Bảng chưa có hồ sơ → nhập form → **Cập nhật hồ sơ** = `INSERT` | `UserProfileDAO.insert` |
| U | Sửa họ tên / SĐT / phương tiện / chip phong cách → **Cập nhật hồ sơ** = `UPDATE` (cột `updated_at` vẫn được ghi trong DB, không hiển thị) | `UserProfileDAO.update` |

Kiểm tra dữ liệu: họ tên bắt buộc (≤ 60 ký tự); SĐT có thể trống, nếu nhập phải 10 số bắt đầu bằng 0 (chấp nhận `0988.123.456`, `0988 123 456`).
Phong cách lưu dạng `Thiên nhiên,Ẩm thực,...` đúng như dữ liệu mẫu.

Module 1 **chỉ đọc/ghi** bảng `user_profile`, không đụng bảng khác.

## Danh sách file của Module 1

```
app/src/main/java/com/haui/tripweave/model/UserProfile.java
app/src/main/java/com/haui/tripweave/database/UserProfileDAO.java
app/src/main/java/com/haui/tripweave/ui/profile/ProfileFragment.java
app/src/main/java/com/haui/tripweave/ui/profile/ProfileActivity.java
app/src/main/java/com/haui/tripweave/ui/profile/ProfileContract.java
app/src/main/res/layout/fragment_profile.xml
app/src/main/res/layout/activity_profile.xml
app/src/main/res/values/styles_profile.xml
app/src/main/res/drawable/bg_profile_input.xml
app/src/main/res/drawable/bg_profile_spinner.xml
app/src/main/res/drawable/bg_profile_button.xml
app/src/main/res/drawable/bg_profile_chip.xml
app/src/main/res/drawable/bg_profile_avatar.xml
app/src/main/res/drawable/ic_profile_arrow_down.xml
app/src/main/res/color/profile_chip_text.xml
docs/MODULE1_PROFILE.md
app/src/debug/AndroidManifest.xml   (chỉ bản debug, để chạy thử bằng adb)
scripts/run-profile.ps1             (lệnh chạy thử trên máy ảo)
```

Thay đổi duy nhất ở file dùng chung: **1 dòng** trong `AndroidManifest.xml`:

```xml
<activity android:name=".ui.profile.ProfileActivity" android:exported="false" />
```

Màu dùng lại từ `colors.xml` chung (`green`, `green_dark`, `bg`, `text`, `muted`, `line`, `white`), drawable dùng lại `bg_header`, `bg_card`. Không sửa file nào của module khác.

## Cách tích hợp (cho người ghép code)

**Cách 1 — Bottom Navigation** (nhánh `feature/poi` đã có mục `nav_profile` "Hồ sơ"):

```java
import com.haui.tripweave.ui.profile.ProfileFragment;
...
} else if (itemId == R.id.nav_profile) {
    selectedFragment = new ProfileFragment();
}
```

**Cách 2 — Explicit Intent** từ bất kỳ màn hình nào:

```java
import com.haui.tripweave.ui.profile.ProfileActivity;
...
startActivity(new Intent(this, ProfileActivity.class));
```

`ProfileFragment` là `androidx.fragment.app.Fragment` (có sẵn qua `appcompat`). `ProfileActivity` kế thừa `FragmentActivity` nên chạy được với theme hiện tại `Theme.TripWeave`, không bắt buộc theme AppCompat.

## Chạy thử trên máy ảo bằng lệnh

Cần: Android Studio đã tạo ít nhất 1 máy ảo (Device Manager) và **JDK 21** (Gradle của dự án yêu cầu Java 21, JBR của Android Studio là Java 25 nên không dùng được):

```powershell
winget install --id Microsoft.OpenJDK.21 -e
```

Mở PowerShell mới tại thư mục gốc dự án rồi chạy:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\run-profile.ps1
```

Script `scripts/run-profile.ps1` sẽ: bật máy ảo đầu tiên (nếu chưa bật) → chờ khởi động xong → `gradlew :app:installDebug` bằng JDK 21 → mở thẳng `ProfileActivity`.

- Chỉ mở lại app, không build: thêm `-NoBuild`.
- Chọn máy ảo khác: thêm `-Avd Ten_May_Ao` (xem tên bằng `emulator -list-avds`).
- Xem lỗi crash: `adb logcat -s AndroidRuntime`.

Để lệnh `adb am start` mở được `ProfileActivity`, file `app/src/debug/AndroidManifest.xml` đặt `exported="true"` **chỉ cho bản debug**; bản release vẫn `exported="false"`. Không cần sửa `MainActivity`.

> Mở thẳng `ProfileActivity` thì `DatabaseInstaller` (gọi trong `MainActivity`) không chạy, nên DB được tạo bởi `DatabaseHelper.onCreate` (seed 2 chuyến). Bảng `user_profile` ở cả hai nguồn đều giống nhau.

## Kiểm thử nhanh

1. Mở màn hình → thẻ hiện “Nhóm 9 - HaUI Traveler”, SĐT `0987654321`, Xe máy, 4 chip được chọn (Thiên nhiên, Ẩm thực, Chụp ảnh, Tiết kiệm).
2. Đổi tên, chọn thêm chip “Văn hóa”, đổi phương tiện “Ô tô” → **Cập nhật hồ sơ** → thẻ tóm tắt đổi theo; tắt mở app vẫn còn.
3. Xóa trống họ tên → Cập nhật → báo lỗi, không ghi DB.
4. SĐT `12345` → báo lỗi; `0988.123.456` → lưu được.
5. Ô “Phương tiện mặc định” có mũi tên xuống, chạm mở danh sách Xe máy / Ô tô / Xe khách.
