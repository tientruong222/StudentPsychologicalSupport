# CURRENT_STATES.md — Trạng thái hiện tại & Quyết định kỹ thuật

> File này ghi nhận toàn bộ tiến độ thực tế, các thành phần đã xây dựng, quyết định thiết kế/kỹ thuật đã chốt và những việc cần làm tiếp theo của dự án **"Hỗ trợ tâm lý sinh viên"** (Android Native, Jetpack Compose, Material 3).
> Cập nhật lần cuối: 21/10/2026.

---

## 1. Tổng quan dự án & Cấu hình môi trường

- **Nền tảng**: Android Native, Kotlin, Jetpack Compose, Material 3.
- **Package gốc**: `com.example.studentpsychologicalsupport`.
- **Mã nguồn giao diện gốc**: Stitch project `1337833832497070666` (20 màn hình mobile).
- **Theme**: Chỉ hỗ trợ **Light Theme** (nền sáng `#F8FAF9`, không có Dark Theme theo yêu cầu).
- **Chiến lược phát triển**: **Fake-first, Remote-ready**. Toàn bộ dữ liệu hiện tại là dữ liệu giả thuần Kotlin trong tầng domain/fake, sẵn sàng hoán đổi khi có Swagger API từ nhóm backend Spring Boot.
- **Phiên bản & Thư viện đã cố định**:
  - `compileSdk`: 36.1, `minSdk`: 24, `targetSdk`: 36.1.
  - `androidx.core:core-ktx`: Cố định phiên bản `1.15.0` (phiên bản `1.19.0` yêu cầu API 37 gây lỗi build).
  - Phông chữ: `Plus Jakarta Sans` (tải qua Google Fonts Provider kèm chứng chỉ bảo mật `res/values/font_certs.xml`).

---

## 2. Tiến độ triển khai thực tế

### 2.1 Hệ thống Theme & Design Tokens (`ui/theme/`) — [ĐÃ HOÀN THÀNH]
- **`Color.kt`**:
  - Khai báo token màu đơn hex chuẩn từ Stitch:
    - Primary Teal: `#1E564F`
    - Terracotta / SOS Accent: `#BA3814`
    - Soft Mint Background: `#E6F0ED`
    - App Background: `#F8FAF9`, Card Surface: `#FFFFFF`
    - Alert Background: `#FEF3C7`, Alert Border: `#FDE68A`
    - Text colors: Deep Teal `#0F2E2A`, Slate `#475569`, Muted `#64748B`, Border `#E2E8F0`
  - Đóng gói qua `LightColorScheme` (M3) và `AppColors` mở rộng (`AppTheme.colors` / `MaterialTheme.appColors`).
- **`Type.kt`**: Cấu hình typography M3 dựa trên font `Plus Jakarta Sans`, font sizes cố định theo bảng quy chuẩn.
- **`Shape.kt`**: Bo góc quy chuẩn: `extraSmall` (4dp), `small` (8dp), `medium` (12dp), `large` (16dp), `extraLarge` (24dp).
- **`Spacing.kt`**: Quản lý padding, khoảng cách, chiều cao component theo bội số 4/8dp (`MaterialTheme.spacing`).
- **`Theme.kt`**: Áp dụng Light Theme, liên kết `CompositionLocalProvider` cho colors và spacing, tuân thủ `enableEdgeToEdge()`.
- **`ThemePreview.kt`**: Composable Preview trực quan toàn bộ hệ thống token màu, font, shape và nút bấm.

---

### 2.2 Các Component tái sử dụng (`ui/components/`) — [ĐÃ HOÀN THÀNH]
Mọi component đều tuân thủ nguyên tắc **Stateless**, nhận state và callback qua tham số, vùng chạm tối thiểu 48dp, có `@Preview`:

1. **`BrandHeader.kt`**: Huy hiệu bo tròn teal mang icon trái tim + tiêu đề lớn & phụ đề.
2. **`AppTextField.kt`**: Ô nhập liệu chuẩn Stitch (label ngoài phía trên, bo góc 12dp, viền xám nhạt, hỗ trợ ẩn/hiện mật khẩu).
3. **`PrimaryButton.kt`**: Nút hành động chính cao 48dp, màu teal, bo góc 12dp, hỗ trợ trạng thái `isLoading` với vòng quay `CircularProgressIndicator`.
4. **`ActionCard.kt`**: Thẻ nội dung bo góc 16dp, hiển thị tiêu đề, mô tả và đường link hành động mũi tên.
5. **`TopBackBar.kt`**: Thanh điều hướng trên cùng kèm nút Back tối thiểu 48dp touch target và tiêu đề màn hình.
6. **`NoticeCallout.kt`**: Khối cảnh báo/ghi chú nền vàng hổ phách `#FEF3C7`, viền `#FDE68A`, bo góc 12dp kèm icon chữ i.
7. **`SosCard.kt`**: Khối kích hoạt SOS khẩn cấp trung tâm.
8. **`UpcomingAppointmentCard.kt`**: Thẻ lịch hẹn sắp tới với huy hiệu ngày/thứ nổi bật, thông tin chuyên viên, badge trạng thái và trạng thái rỗng (empty state).
9. **`QuickActionButton.kt`**: Thẻ chức năng nhanh dạng lưới 2 cột, icon vector chuyển từ SVG của Stitch.
10. **`BottomNavBar.kt`**: Thanh điều hướng đáy 4 tab chuẩn vai trò sinh viên: *Trang chủ*, *Lịch hẹn*, *Hồ sơ*, *Cá nhân*.

---

### 2.3 Màn hình đã hoàn thành (Screens)

| # | Màn hình | Package | Trạng thái | Chi tiết đã triển khai |
|---|---|---|---|---|
| 1 | **Đăng nhập** | `ui/screens/login/` | **Xong** | `LoginScreen.kt`, `LoginViewModel.kt`, `LoginUiState.kt`. Nhập MSSV/Email, mật khẩu, nút Đăng nhập, link Đăng ký & Xác minh người liên hệ. |
| 2 | **Đăng ký tài khoản** | `ui/screens/register/` | **Xong** | `RegisterScreen.kt`, `RegisterViewModel.kt`, `RegisterUiState.kt`. Nhập họ tên, MSSV, email trường, mật khẩu, xác nhận mật khẩu; Callout quy định dùng email trường. |
| 3 | **Trang chủ** | `ui/screens/home/` | **Xong** | `HomeScreen.kt`, `HomeViewModel.kt`, `HomeUiState.kt`. Thẻ SOS chống bấm nhầm, Thẻ lịch hẹn sắp tới, Lưới 4 nút tác vụ nhanh, Thanh điều hướng đáy. |
| 4 | **Quyền sử dụng dữ liệu** | `ui/screens/dataprivacy/` | **Xong** | `DataPrivacyScreen.kt`, `DataPrivacyViewModel.kt`, `DataPrivacyUiState.kt`. 4 mục chính sách thu thập/bảo mật, 3 tùy chọn đồng ý, cam kết bảo mật & SOS luôn khả dụng. |

---

### 2.4 Tầng Domain & Tài nguyên dùng chung
- **`core/EmergencyContacts.kt`**: Nơi duy nhất tập trung số hotline/đường dây nóng khẩn cấp. Hiện đặt placeholder `TODO_PROVIDE_BY_OWNER` chờ chủ dự án cung cấp số thực tế.
- **`domain/model/Appointment.kt`**: Model thuần Kotlin biểu diễn lịch hẹn tham vấn (`id`, `counselorName`, `counselorTitle`, `dateTime`, `location`, `status`, `isOnline`).
- **`res/values/strings.xml`**: Tập trung 100% chuỗi giao diện người dùng tiếng Việt có dấu. Không hardcode text trong Composable.

---

## 3. Các quyết định kỹ thuật & UX quan trọng

1. **Trải nghiệm kích hoạt SOS (Chống bấm nhầm)**:
   - **Vấn đề**: Thẻ SOS nằm tại vị trí trung tâm Trang chủ. Nếu nhấn một chạm thông thường (single click) sẽ rất dễ bị bấm nhầm khi cuộn trang hoặc thao tác tay.
   - **Quyết định đã chốt**: Áp dụng cơ chế **Nhấn & Giữ trong 3 giây (Press & Hold 3s)**.
   - **Triển khai**: Khi người dùng nhấn giữ, vòng cung tiến trình (`Canvas` drawArc) màu trắng chạy từ 0 đến 360 độ xung quanh biểu tượng SOS. Nếu nhả tay trước 3s, tiến trình tự reset về 0. Khi giữ đủ 3s, thiết bị rung nhẹ (haptic feedback) và kích hoạt chuyển sang luồng SOS. Đồng thời vẫn có nút "Gọi hotline khẩn cấp" trực tiếp phía dưới.

2. **Xử lý Icon Vector từ Stitch**:
   - Để tránh việc thêm thư viện ngoài không kiểm soát hoặc mất chi tiết icon đặc thù của Stitch, các path SVG gốc từ Stitch được trích xuất và render trực tiếp thành `ImageVector` qua `PathParser().parsePathString(pathData).toNodes()`.

3. **Khắc phục sự cố Preview trên Android Studio Layoutlib**:
   - **Thứ tự modifier trong Scaffold**: `Modifier.padding(paddingValues)` phải đứng **trước** `.verticalScroll(rememberScrollState())`. Nếu cuộn đặt trước hoặc Canvas không giới hạn chiều cao, Layoutlib sẽ tính toán chiều cao vô hạn dẫn tới crash Preview.
   - **Bộ nhớ đệm `R$string`**: Khi bổ sung key mới vào `strings.xml`, Android Studio Preview Layoutlib có thể bị cache và báo lỗi `NoSuchFieldError`. Cần chạy `./gradlew clean assembleDebug` hoặc Rebuild Project để đồng bộ lại file R.

4. **Quản lý dữ liệu nhạy cảm**:
   - Tuyệt đối không log thông tin người dùng, MSSV, mật khẩu, nội dung tư vấn hay kết quả khảo sát ra Logcat/Console.

---

## 4. Danh mục màn hình theo Module & Thứ tự tiếp theo

Xem chi tiết trong mục 7 của [ARCHITECTURE.md](file:///d:/StudentPsychologicalSupport/docs/ARCHITECTURE.md).

Tóm tắt các module:
- **Module 1**: Xác thực & Khởi tạo tài khoản (`login` [Xong], `register` [Xong], `dataprivacy` [Xong]) — **100% HOÀN THÀNH**.
- **Module 2**: Không gian chính của Sinh viên (`home` [Xong], `profile`, `studentdetail`).
- **Module 3**: Tham vấn & Hỗ trợ sinh viên (`appointments`, `booking`, `supportrequest`, `requestsent`).
- **Module 4**: Đánh giá & Khảo sát tâm lý (`survey`, `surveyresult`).
- **Module 5**: Mạng lưới an toàn & Người liên hệ (`safecontacts`, `addcontact`, `verifycontact`, `alerts`, `emergencyalert`).
- **Module 6**: Xử lý tình huống khẩn cấp (`sossent`, `sosfailed`, `sosoffhours`).

---

## 5. Màn hình tiếp theo chuẩn bị thực hiện

- Màn hình tiếp theo theo thứ tự ưu tiên: **Lịch hẹn (`appointments`)** thuộc Module 3 (Tham vấn & Hỗ trợ).
- *Quy trình*: Soạn kế hoạch chi tiết -> Trình người dùng xác nhận -> Nhận phản hồi -> Tiến hành triển khai.
