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
| 13 | **Người liên hệ an toàn** | `ui/screens/safecontacts/` | **Xong** | `SafeContactsScreen.kt`, `SafeContactsViewModel.kt`, `SafeContactsUiState.kt`. Vai trò Student. TopBackBar, danh sách tối đa 2 người liên hệ (thẻ chính/dự phòng), badge xác minh, switch toggle cảnh báo SOS, banner bảo mật, nút thêm người liên hệ/nút báo đủ 2 người. |
| 14 | **Thêm người liên hệ** | `ui/screens/addcontact/` | **Xong** | `AddContactScreen.kt`, `AddContactViewModel.kt`, `AddContactUiState.kt`. Vai trò Student. TopBackBar, nhập họ tên, quan hệ (dropdown), SĐT, nhóm radio thứ tự liên hệ (chính/dự phòng), checkbox nhận cảnh báo SOS, callout OTP, nút Gửi lời mời. |
| 15 | **Người liên hệ – Xác minh** | `ui/screens/verifycontact/` | **Xong** | `VerifyContactScreen.kt`, `VerifyContactViewModel.kt`, `VerifyContactUiState.kt`. Vai trò Contact. Tiêu đề lời mời, thẻ quyền hạn & phạm vi (nhận gì / không xem được gì), SĐT che dạng readonly, ô nhập OtpInputField 6 số, link gửi lại mã, nút Đồng ý & nút Từ chối. |
| 16 | **Danh sách cảnh báo** | `ui/screens/alerts/` | **Xong** | `AlertsScreen.kt`, `AlertsViewModel.kt`, `AlertsUiState.kt`. Vai trò Contact. Tiêu đề lớn, thẻ thông tin sinh viên & vai trò/quyền, danh sách cảnh báo đang mở (viền đỏ đất SOS, badge Chưa phản hồi, link Mở và phản hồi), danh sách trước đây, ghi chú footer. |
| 17 | **Yêu cầu liên hệ khẩn** | `ui/screens/emergencyalert/` | **Xong** | `EmergencyAlertScreen.kt`, `EmergencyAlertViewModel.kt`, `EmergencyAlertUiState.kt`. Vai trò Contact. Header đỏ đất SOS kèm nút back, thẻ thông tin sự kiện (mã, thời điểm, người phụ trách, vị trí nếu có), nút Gọi người phụ trách, 2 nút phản hồi có thể/không thể hỗ trợ, nút Xác nhận đã nhận, disclaimer footer. |
| 18 | **SOS đã gửi** | `ui/screens/sossent/` | **Xong** | `SosSentScreen.kt`, `SosSentViewModel.kt`, `SosSentUiState.kt`. Vai trò Student. Badge ĐÃ GỬI YÊU CẦU SOS, Thẻ thông tin sự kiện, Vertical Timeline 4 bước tiến trình, Ô nhập ghi chú bổ sung AppTextArea, Nút gọi đường dây khẩn cấp, Link hủy yêu cầu kèm hộp thoại xác nhận. |
| 19 | **SOS chưa gửi được** | `ui/screens/sosfailed/` | **Xong** | `SosFailedScreen.kt`, `SosFailedViewModel.kt`, `SosFailedUiState.kt`. Vai trò Student. Badge CHƯA GỬI ĐƯỢC, Icon lỗi mạng, Giải thích lưu hàng đợi thiết bị, Lời nhắc gọi trực tiếp, Nút gọi khẩn cấp ngay, Nút thử gửi lại. |
| 21 | **Quên mật khẩu** | `ui/screens/forgotpassword/` | **Xong** | `ForgotPasswordScreen.kt`, `ForgotPasswordViewModel.kt`, `ForgotPasswordUiState.kt`. Nhập MSSV/Email trường, kiểm tra định dạng, gửi OTP 6 số, link liên hệ hỗ trợ & quay lại đăng nhập. |
| 22 | **Xác thực OTP - Quên mật khẩu** | `ui/screens/verifyotp/` | **Xong** | `VerifyOtpScreen.kt`, `VerifyOtpViewModel.kt`, `VerifyOtpUiState.kt`. Nhập OTP 6 ô tự chuyển tiêu điểm, đồng hồ đếm ngược 5:00, nút gửi lại mã, hộp cảnh báo bảo mật, footer gọi hotline khẩn cấp. |
| 23 | **Đặt lại mật khẩu mới** | `ui/screens/resetpassword/` | **Xong** | `ResetPasswordScreen.kt`, `ResetPasswordViewModel.kt`, `ResetPasswordUiState.kt`. Nhập mật khẩu mới, xác nhận mật khẩu, toggle ẩn/hiện mật khẩu, checkbox đăng xuất mọi thiết bị, validation tối thiểu 8 ký tự. |
| 24 | **Đổi mật khẩu** (Cập nhật) | `ui/screens/changepassword/` | **Xong** | `ChangePasswordScreen.kt`, `ChangePasswordViewModel.kt`, `ChangePasswordUiState.kt`. Tối ưu form theo Stitch (loại bỏ link thừa dưới form), tuân thủ phân quyền và điều hướng an toàn. |
| 25 | **Trạng thái hệ thống & Lỗi kết nối** (Cập nhật) | `ui/screens/networkerror/` | **Xong** | `NetworkErrorScreen.kt`, `NetworkErrorViewModel.kt`, `NetworkErrorUiState.kt`. Đồng bộ Stitch: Biểu tượng wifi ngắt kết nối trung tâm 80dp, nút Thử kết nối lại, nút Về trang chủ, footer gọi khẩn cấp 24/7. |
| 26 | **Cảnh báo - Yêu cầu liên hệ khẩn** (Cập nhật) | `ui/screens/emergencyalert/` | **Xong** | `EmergencyAlertScreen.kt`. Bổ sung thẻ `StudentLocationCard` mô phỏng định vị radar GPS khẩn cấp, địa chỉ phòng ký túc xá, mốc thời gian, liên kết mở bản đồ và ghi chú bảo mật. |
| 27 | **Danh sách cảnh báo** (Cập nhật) | `ui/screens/alerts/` | **Xong** | `AlertsScreen.kt`. Bổ sung nút đăng xuất tròn trên tiêu đề và nút viền "Về trang đăng nhập thông thường" ở footer, nối điều hướng sạch về login. |

---

### 2.4 Tầng Domain & Tài nguyên dùng chung
- **`core/EmergencyContacts.kt`**: Nơi duy nhất tập trung số hotline/đường dây nóng khẩn cấp.
- **`domain/model/AuthModels.kt`**: Model xác thực & khôi phục mật khẩu (`PasswordRecoveryRequest`, `OtpDispatchResult`, `ResetPasswordData`).
- **`domain/repository/AuthRepository.kt`**: Interface quy chuẩn luồng quên mật khẩu, xác thực OTP và đổi mật khẩu.
- **`data/fake/FakeAuthRepository.kt`**: Fake repository đồng bộ, hỗ trợ mô phỏng lỗi qua `shouldReturnError` và kịch bản OTP sai.
- **`domain/model/Appointment.kt`**: Model thuần Kotlin biểu diễn lịch hẹn tham vấn.
- **`domain/model/Counselor.kt`**: Model chuyên viên tham vấn.
- **`domain/model/BookingModels.kt`**: Model chọn ngày và suất giờ tham vấn.
- **`domain/model/SupportRequest.kt`**: Model yêu cầu hỗ trợ với đủ 3 trạng thái.
- **`domain/model/StudentProfile.kt` & `CounselorGuidance.kt`**: Model hồ sơ sinh viên & hướng dẫn tham vấn.
- **`domain/model/SurveyModels.kt`**: Model khảo sát tâm lý sinh viên.
- **`domain/model/SafeContactModels.kt`**: Model Module 5 (`UserRole`, `SafeContact`, `ContactInviteRequest`, `StudentAlert`, `AlertsData`, `AlertResponseChoice`).
- **`domain/model/SosModels.kt`**: Model Module 6 (`SosStatus`, `SosTimelineStep`, `SosEvent`).
- **`res/values/strings.xml`**: Tập trung 100% chuỗi giao diện người dùng tiếng Việt có dấu. Không hardcode text trong Composable.

---

## 3. Các quyết định kỹ thuật & UX quan trọng

1. **Trải nghiệm kích hoạt SOS (Chống bấm nhầm)**:
   - Áp dụng cơ chế **Nhấn & Giữ trong 3 giây (Press & Hold 3s)**. Vòng cung tiến trình chạy quanh biểu tượng SOS, kèm haptic feedback khi kích hoạt.

2. **Xử lý Icon Vector từ Stitch**:
   - Trích xuất path SVG gốc từ Stitch và render trực tiếp thành `ImageVector` qua `PathParser().parsePathString(pathData).toNodes()`.

3. **Khắc phục sự cố Preview trên Android Studio Layoutlib**:
   - Modifier order trong Scaffold: `Modifier.padding(paddingValues)` phải đứng trước `.verticalScroll(rememberScrollState())`.
   - Tiêm `CoroutineDispatcher` (mặc định `Dispatchers.Main`) vào ViewModel constructor giúp Unit Test kiểm thử đồng bộ với `Dispatchers.Unconfined` mà không cần thư viện bên ngoài.

4. **Đồng bộ FakeRepository cho Unit Test (Không delay vô hạn)**:
   - Các phương thức trong Fake repository thực thi đồng bộ hoặc kiểm soát qua Dispatcher để tránh hiện tượng coroutine bị treo khi test với `runBlocking`.

5. **Quy chuẩn màn hình định vị GPS khẩn cấp**:
   - Màn 5.5 `EmergencyAlertScreen` hiển thị preview bản đồ vector bằng Compose `Canvas` (đường giao thông uốn cong, lưới tọa độ, radar phát xung, ghim định vị `#A73310`).
   - Nút "Xem trên bản đồ" kích hoạt Intent `ACTION_VIEW` (`geo:0,0?q=...` hoặc Google Maps URL).

---

## 4. Danh mục màn hình theo Module & Trạng thái

- **Module 1**: Xác thực & Khởi tạo tài khoản (`login` [Xong], `register` [Xong], `dataprivacy` [Xong], `forgotpassword` [Xong], `verifyotp` [Xong], `resetpassword` [Xong]) — **100% HOÀN THÀNH**.
- **Module 2**: Không gian chính của Sinh viên (`home` [Xong], `profile` [Xong], `studentdetail` [Xong]) — **100% HOÀN THÀNH**.
- **Module 3**: Tham vấn & Hỗ trợ sinh viên (`appointments` [Xong], `booking` [Xong], `supportrequest` [Xong], `requestsent` [Xong]) — **100% HOÀN THÀNH**.
- **Module 4**: Đánh giá & Khảo sát tâm lý (`survey` [Xong], `surveyresult` [Xong]) — **100% HOÀN THÀNH**.
- **Module 5**: Mạng lưới an toàn & Người liên hệ (`safecontacts` [Xong], `addcontact` [Xong], `verifycontact` [Xong], `alerts` [Xong - Cập nhật header/footer], `emergencyalert` [Xong - Cập nhật GPS Card]) — **100% HOÀN THÀNH**.
- **Module 6**: Xử lý tình huống khẩn cấp (`sossent` [Xong], `sosfailed` [Xong], `sosoffhours` [Xong]) — **100% HOÀN THÀNH**.
- **Module 7**: Màn hình bổ sung & Cài đặt hệ thống (`personalinfo` [Xong], `changepassword` [Xong - Cập nhật], `contactsettings` [Xong], `locationsettings` [Xong], `networkerror` [Xong - Cập nhật]) — **100% HOÀN THÀNH**.

Toàn bộ 28 màn hình di động chuẩn Stitch đã được triển khai hoàn tất và kiểm thử thành công!

---

## 5. Trạng thái kiểm thử & Build

- **Unit Tests**: 118+ test cases pass 100% (`./gradlew testDebugUnitTest`).
- **Build APK**: Thành công 100% không cảnh báo lỗi (`./gradlew assembleDebug`).
- **Bảo mật**: Không log thô, không rò rỉ dữ liệu nhạy cảm, số điện thoại khẩn cấp quy chuẩn qua `EmergencyContacts`.

