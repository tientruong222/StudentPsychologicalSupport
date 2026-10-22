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
| 3 | **Quyền sử dụng dữ liệu** | `ui/screens/dataprivacy/` | **Xong** | `DataPrivacyScreen.kt`, `DataPrivacyViewModel.kt`, `DataPrivacyUiState.kt`. 4 mục chính sách thu thập/bảo mật, 3 tùy chọn đồng ý, cam kết bảo mật & SOS luôn khả dụng. |
| 4 | **Trang chủ** | `ui/screens/home/` | **Xong** | `HomeScreen.kt`, `HomeViewModel.kt`, `HomeUiState.kt`. Thẻ SOS chống bấm nhầm, Thẻ lịch hẹn sắp tới, Lưới 4 nút tác vụ nhanh, Thanh điều hướng đáy. |
| 5 | **Hồ sơ** | `ui/screens/profile/` | **Xong** | `ProfileScreen.kt`, `ProfileViewModel.kt`, `ProfileUiState.kt`. Thẻ tóm tắt hồ sơ & chuyên viên phụ trách, Danh sách hướng dẫn & bài tập từ các buổi tham vấn, Ghi chú bảo mật footer, Tab Hồ sơ. |
| 6 | **Cá nhân - Hồ sơ SV** | `ui/screens/studentdetail/` | **Xong** | `StudentDetailScreen.kt`, `StudentDetailViewModel.kt`, `StudentDetailUiState.kt`. Avatar tròn viết tắt, Họ tên/MSSV/Khoa/Lớp, 2 nhóm card menu cài đặt, Khối tiền sử tâm lý bảo mật tuyệt đối (không log), Hộp thoại xác nhận đăng xuất. |
| 7 | **Lịch hẹn** | `ui/screens/appointments/` | **Xong** | `AppointmentsScreen.kt`, `AppointmentsViewModel.kt`, `AppointmentsUiState.kt`. SegmentedTabControl 2 tab ("Sắp tới" / "Đã qua"), thẻ lịch hẹn kèm badge AppColors (3 trạng thái), đề nghị đổi, hủy lịch, xem hướng dẫn, nút đặt lịch mới. |
| 8 | **Đặt lịch tham vấn** | `ui/screens/booking/` | **Xong** | `BookingScreen.kt`, `BookingViewModel.kt`, `BookingUiState.kt`. TopBackBar, chọn chuyên viên, chọn ngày T2-T6, lưới 3 cột suất giờ (gạch ngang suất đã đặt), AppTextArea lý do, nút gửi yêu cầu. |
| 9 | **Gửi yêu cầu hỗ trợ** | `ui/screens/supportrequest/` | **Xong** | `SupportRequestScreen.kt`, `SupportRequestViewModel.kt`, `SupportRequestUiState.kt`. TopBackBar kèm link "Đã gửi", 4 nhóm vấn đề qua AppRadioOption, AppTextArea mô tả, Banner cảnh báo SOS, nút gửi yêu cầu. |
| 10 | **Yêu cầu đã gửi** | `ui/screens/requestsent/` | **Xong** | `RequestSentScreen.kt`, `RequestSentViewModel.kt`, `RequestSentUiState.kt`. TopBackBar, danh sách yêu cầu có đủ 3 trạng thái badge (Chờ tiếp nhận, Đã tiếp nhận, Đã chuyển lịch hẹn), nút gửi yêu cầu mới, Bottom bar. |
| 11 | **Khảo sát cơ bản** | `ui/screens/survey/` | **Xong** | `SurveyScreen.kt`, `SurveyViewModel.kt`, `SurveyUiState.kt`. TopBackBar, Badge phiên bản v1.0, Thanh tiến trình, Thẻ câu hỏi kèm dấu sao đỏ bắt buộc, Danh sách radio options, Điều hướng Câu trước/tiếp & Nộp phiếu, Callout không chẩn đoán. |
| 12 | **Kết quả khảo sát** | `ui/screens/surveyresult/` | **Xong** | `SurveyResultScreen.kt`, `SurveyResultViewModel.kt`, `SurveyResultUiState.kt`. Thẻ kết quả điểm số (5/15), Badge Hoàn tất, Mô tả mức độ mẫu tham khảo, Callout khẳng định không chẩn đoán & không gửi cảnh báo, Thẻ gợi ý bước tiếp theo, Nút đặt lịch trao đổi & Về trang chủ. |

---

### 2.4 Tầng Domain & Tài nguyên dùng chung
- **`core/EmergencyContacts.kt`**: Nơi duy nhất tập trung số hotline/đường dây nóng khẩn cấp.
- **`domain/model/Appointment.kt`**: Model thuần Kotlin biểu diễn lịch hẹn tham vấn (`id`, `dayOfWeek`, `dayOfMonth`, `title`, `time`, `locationOrCounselor`, `status`, `hasGuidanceNote`, `guidanceNoteText`).
- **`domain/model/Counselor.kt`**: Model chuyên viên tham vấn (`id`, `name`, `avatarInitials`, `specialty`).
- **`domain/model/BookingModels.kt`**: Model chọn ngày `BookingDateOption` và suất giờ `TimeSlot` (hỗ trợ cờ `isAvailable`).
- **`domain/model/SupportRequest.kt`**: Model yêu cầu hỗ trợ với đủ 3 trạng thái (`PENDING`, `ACCEPTED`, `CONVERTED_TO_APPOINTMENT`).
- **`domain/model/StudentProfile.kt` & `CounselorGuidance.kt`**: Model hồ sơ sinh viên & hướng dẫn tham vấn.
- **`domain/model/SurveyModels.kt`**: Model khảo sát tâm lý sinh viên (`SurveyOption`, `SurveyQuestion`, `Survey`, `SurveyResult`).
- **`domain/repository/SupportRepository.kt`**: Interface repository quản lý lịch hẹn, đặt lịch và yêu cầu hỗ trợ.
- **`domain/repository/SurveyRepository.kt`**: Interface repository quản lý khảo sát tâm lý và nộp kết quả.
- **`data/fake/FakeSupportRepository.kt`**: Fake repository mô phỏng đầy đủ dữ liệu 3 trạng thái, danh sách rỗng (`returnEmptyList`) và lỗi hệ thống (`shouldReturnError`).
- **`data/fake/FakeSurveyRepository.kt`**: Fake repository mô phỏng 5 câu hỏi sàng lọc mẫu (0-3 điểm/câu, tối đa 15 điểm), 3 ngưỡng mức độ mẫu tham khảo, mô phỏng lỗi qua `shouldReturnError`.
- **`res/values/strings.xml`**: Tập trung 100% chuỗi giao diện người dùng tiếng Việt có dấu. Không hardcode text trong Composable.

---

## 3. Các quyết định kỹ thuật & UX quan trọng

1. **Trải nghiệm kích hoạt SOS (Chống bấm nhầm)**:
   - Áp dụng cơ chế **Nhấn & Giữ trong 3 giây (Press & Hold 3s)**. Vòng cung tiến trình chạy quanh biểu tượng SOS, kèm haptic feedback khi kích hoạt.

2. **Xử lý Icon Vector từ Stitch**:
   - Trích xuất path SVG gốc từ Stitch và render trực tiếp thành `ImageVector` qua `PathParser().parsePathString(pathData).toNodes()`.

3. **Khắc phục sự cố Preview trên Android Studio Layoutlib**:
   - Modifier order trong Scaffold: `Modifier.padding(paddingValues)` phải đứng trước `.verticalScroll(rememberScrollState())`.
   - Tiêm `CoroutineDispatcher` (mặc định `Dispatchers.IO`) vào ViewModel constructor giúp Unit Test kiểm thử đồng bộ với `Dispatchers.Unconfined` mà không cần thư viện bên ngoài.

4. **Đầy đủ 3 trạng thái & Danh sách rỗng (Empty State) cho Module 3**:
   - `FakeSupportRepository` hỗ trợ cờ `returnEmptyList` để hiển thị giao diện khi sinh viên chưa có lịch hẹn hoặc chưa gửi yêu cầu hỗ trợ nào.
   - Các badge trạng thái sử dụng `AppBadgeStyle` liên kết chặt chẽ với `AppColors`.

5. **Nguyên tắc không chẩn đoán & dữ liệu mẫu cho Module 4**:
   - Khảo sát và kết quả tuân thủ nghiêm ngặt: Bộ câu hỏi và cách tính điểm là dữ liệu mẫu phục vụ trao đổi với chuyên viên.
   - Giao diện và Fake Repository KHÔNG đưa ra kết luận chẩn đoán y khoa/tâm thần học, KHÔNG tự kê đơn/lời khuyên điều trị, KHÔNG kích hoạt cảnh báo tới người thân hoặc mạng lưới.

---

## 4. Danh mục màn hình theo Module & Thứ tự tiếp theo

- **Module 1**: Xác thực & Khởi tạo tài khoản (`login` [Xong], `register` [Xong], `dataprivacy` [Xong]) — **100% HOÀN THÀNH**.
- **Module 2**: Không gian chính của Sinh viên (`home` [Xong], `profile` [Xong], `studentdetail` [Xong]) — **100% HOÀN THÀNH**.
- **Module 3**: Tham vấn & Hỗ trợ sinh viên (`appointments` [Xong], `booking` [Xong], `supportrequest` [Xong], `requestsent` [Xong]) — **100% HOÀN THÀNH**.
- **Module 4**: Đánh giá & Khảo sát tâm lý (`survey` [Xong], `surveyresult` [Xong]) — **100% HOÀN THÀNH**.
- **Module 5**: Mạng lưới an toàn & Người liên hệ (`safecontacts`, `addcontact`, `verifycontact`, `alerts`, `emergencyalert`).
- **Module 6**: Xử lý tình huống khẩn cấp (`sossent`, `sosfailed`, `sosoffhours`).

---

## 5. Màn hình tiếp theo chuẩn bị thực hiện

- Màn hình tiếp theo theo thứ tự ưu tiên: **Module 5 (Mạng lưới an toàn & Người liên hệ)**: `safecontacts`, `addcontact`, `verifycontact`, `alerts`, `emergencyalert`.
- *Quy trình*: Dừng lại và báo cáo kết quả hoàn thành Module 4 theo mẫu AGENTS.md mục 9; chờ người dùng chỉ đạo bước tiếp theo.
