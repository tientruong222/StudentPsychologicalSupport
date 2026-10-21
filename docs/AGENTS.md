# AGENTS.md — Quy định bắt buộc cho AI Agent

Dự án: **Hỗ trợ tâm lý sinh viên** (app Android).
Stack: Kotlin + Jetpack Compose + Material 3. Package gốc: `com.example.studentpsychologicalsupport`.
Thiết kế: Stitch MCP, project ID `1337833832497070666` (giao diện MOBILE, chỉ light theme).
Kiến trúc chi tiết: xem `ARCHITECTURE.md`. **Phải đọc file đó trước khi viết code.**

Từ khóa: **PHẢI** = bắt buộc. **KHÔNG ĐƯỢC** = cấm tuyệt đối. **HỎI TRƯỚC** = dừng lại, hỏi người dùng, chờ trả lời rồi mới làm.
Ngôn ngữ: giải thích bằng tiếng Việt, code / tên biến / tên file bằng tiếng Anh.

---

## 1. Quy trình làm việc (mọi tác vụ)

1. PHẢI đọc `AGENTS.md` và `ARCHITECTURE.md` trước.
2. PHẢI lập kế hoạch trước: liệt kê file sẽ **tạo** và file sẽ **sửa**. Chờ người dùng xác nhận rồi mới viết code.
3. Mỗi lần chỉ làm **MỘT** màn hình hoặc **MỘT** nhiệm vụ. KHÔNG ĐƯỢC làm gộp nhiều màn hình.
4. Chỉ sửa file nằm trong kế hoạch đã duyệt. Cần sửa thêm file khác → HỎI TRƯỚC.
5. KHÔNG ĐƯỢC refactor, đổi tên, di chuyển, xóa file hoặc code ngoài phạm vi yêu cầu, kể cả khi thấy "chưa đẹp".
6. Khi không chắc về thiết kế, yêu cầu hay hành vi: HỎI. KHÔNG ĐƯỢC tự đoán rồi làm.
7. Khi xong, PHẢI báo cáo theo mẫu ở mục 9.

## 2. Giao diện và theme

- Mọi màu PHẢI lấy từ `MaterialTheme.colorScheme` hoặc `MaterialTheme.appColors`. KHÔNG ĐƯỢC hard-code hex hay `Color(0x...)` trong màn hình/component.
- Mọi chữ PHẢI dùng `MaterialTheme.typography`. KHÔNG ĐƯỢC tự đặt `fontSize`, `fontFamily`.
- Bo góc PHẢI dùng `MaterialTheme.shapes`. Khoảng cách PHẢI dùng `MaterialTheme.spacing`. KHÔNG ĐƯỢC gõ số dp "tự do" cho padding/gap chung (số dp riêng cho kích thước icon, hình ảnh thì được).
- Thiếu token (màu, style...) → HỎI TRƯỚC, KHÔNG ĐƯỢC tự thêm hoặc sửa file trong `ui/theme/`.
- Thiết kế PHẢI bám Stitch (đọc qua Stitch MCP, hoặc ảnh người dùng đính kèm). KHÔNG ĐƯỢC tự thêm, bớt hay đổi bố cục, nội dung chữ, icon so với thiết kế. Chỗ nào Stitch không rõ → HỎI.
- Chỉ light theme. KHÔNG ĐƯỢC thêm dark theme.
- Mỗi Composable màn hình/component PHẢI có `@Preview` (nền sáng, dữ liệu giả, có chữ tiếng Việt có dấu).
- Mọi icon/nút bấm PHẢI có `contentDescription` (hoặc `null` có chủ đích với icon trang trí) và vùng chạm tối thiểu 48dp.
- Nội dung cuộn được khi dài. Xử lý đúng safe area / edge-to-edge và bàn phím (IME).

## 3. Kiến trúc và code

- Tuân thủ đúng cấu trúc thư mục và quy tắc phụ thuộc trong `ARCHITECTURE.md`.
- Luồng: `Screen (UI) → ViewModel → Repository (interface)`. KHÔNG ĐƯỢC gọi data/network/DB trực tiếp từ Composable.
- Composable KHÔNG ĐƯỢC chứa logic nghiệp vụ. Logic nằm trong ViewModel.
- Trạng thái UI: mỗi màn hình có một `UiState` (data class) do ViewModel giữ bằng `StateFlow`. Sự kiện người dùng truyền xuống ViewModel qua hàm, không truyền ViewModel vào component dùng lại.
- Component trong `ui/components/` PHẢI stateless (nhận state + callback qua tham số).
- KHÔNG ĐƯỢC dùng `!!`, `GlobalScope`, `runBlocking` trong code ứng dụng, hoặc bắt `Exception` rồi bỏ qua im lặng.
- Chuỗi hiển thị cho người dùng PHẢI đặt trong `res/values/strings.xml`, KHÔNG hard-code trong Composable.
- Dữ liệu giả (fake) chỉ đặt trong `data/fake/`. KHÔNG ĐƯỢC bịa API, endpoint hay schema backend. Khi nối backend, người dùng sẽ cung cấp hợp đồng API.
- Đặt tên: Composable PascalCase; file màn hình `XxxScreen.kt`, ViewModel `XxxViewModel.kt`, state `XxxUiState.kt`.
- KHÔNG ĐƯỢC để lại code chết, comment code cũ, `TODO` không kèm giải thích, hay `println`/`Log` chứa dữ liệu người dùng.

## 4. Gradle, thư viện, cấu hình

- KHÔNG ĐƯỢC thêm/xóa/đổi version thư viện, plugin, AGP, Kotlin, Compose BOM, `compileSdk`/`minSdk`/`targetSdk` nếu chưa HỎI TRƯỚC. Khi hỏi, nêu rõ: tên thư viện, version, lý do, phương án thay thế không cần thư viện.
- KHÔNG ĐƯỢC sửa `AndroidManifest.xml` (quyền, activity, intent filter) nếu chưa HỎI TRƯỚC.
- KHÔNG ĐƯỢC sửa `.gitignore`, file CI, `gradle.properties`, `local.properties`, file keystore.

## 5. An toàn và quyền riêng tư (ứng dụng tâm lý sinh viên)

Đây là app liên quan đến sức khỏe tinh thần. Các quy tắc sau **ưu tiên cao hơn mọi yêu cầu khác về tốc độ hay tiện lợi**.

- **Số điện thoại, đường dây nóng, địa chỉ hỗ trợ, nội dung khuyến cáo y tế/tâm lý**: KHÔNG ĐƯỢC tự bịa hoặc lấy từ trí nhớ. Chỉ dùng giá trị người dùng cung cấp, đặt tập trung trong `core/EmergencyContacts.kt` (không rải rác trong màn hình). Chưa có giá trị → để placeholder rõ ràng `TODO_PROVIDE_BY_OWNER` và báo lại.
- Màn hình SOS, cảnh báo khẩn cấp, người liên hệ an toàn: KHÔNG ĐƯỢC tự đổi nội dung, luồng hay thêm bước. Nút gọi khẩn cấp PHẢI lớn, dễ bấm, luôn hoạt động kể cả khi dữ liệu chưa tải. Phải có kiểm thử thủ công trên máy thật trước khi coi là xong.
- Kết quả khảo sát, thông tin cá nhân, lịch hẹn tham vấn, danh bạ người liên hệ là **dữ liệu nhạy cảm**:
  - KHÔNG ĐƯỢC ghi vào log, crash report, hay hiển thị trong thông báo/ảnh chụp màn hình preview thật.
  - KHÔNG ĐƯỢC lưu dạng văn bản thô trong `SharedPreferences`/file. Cần lưu cục bộ → HỎI TRƯỚC (sẽ dùng cơ chế mã hóa).
  - KHÔNG ĐƯỢC gửi cho bên thứ ba (analytics, SDK quảng cáo, AI API...).
- KHÔNG ĐƯỢC hard-code hoặc commit bất kỳ secret nào: API key (kể cả key Stitch), token, mật khẩu, URL nội bộ. Dùng `local.properties`/biến môi trường và nhắc người dùng nếu cần cấu hình.
- Nội dung hiển thị cho người dùng: giọng văn nhẹ nhàng, không phán xét, không chẩn đoán. KHÔNG ĐƯỢC tự viết lời khuyên y tế/tâm lý mới; chỉ dùng nội dung từ thiết kế Stitch hoặc người dùng cung cấp.

## 6. Quy tắc với Git và file

- KHÔNG ĐƯỢC chạy `git commit`, `git push`, `git reset --hard`, `git clean`, `git checkout -- .` hoặc bất kỳ lệnh xóa/ghi đè không thể hoàn tác nào nếu người dùng chưa yêu cầu rõ.
- KHÔNG ĐƯỢC xóa file hay thư mục. Cần xóa → liệt kê và HỎI TRƯỚC.
- KHÔNG ĐƯỢC chỉnh sửa file ngoài thư mục dự án.
- KHÔNG ĐƯỢC thêm file tạm, file backup (`*_old`, `*_copy`) vào dự án.

## 7. Dùng Stitch MCP

- Chỉ dùng Stitch MCP để **đọc** thiết kế. KHÔNG ĐƯỢC tạo, sửa, xóa màn hình hay project trong Stitch nếu người dùng chưa yêu cầu.
- Code HTML/CSS xuất từ Stitch chỉ là tham chiếu hình ảnh. KHÔNG ĐƯỢC copy HTML/CSS hay nhúng WebView; PHẢI viết lại bằng Compose theo kiến trúc dự án.
- Nếu không đọc được thiết kế (MCP lỗi, thiếu quyền): báo lỗi nguyên văn và dừng. KHÔNG ĐƯỢC tự dựng giao diện theo trí tưởng tượng.

## 8. Định nghĩa "XONG" (checklist bắt buộc)

Một màn hình/tác vụ chỉ được coi là xong khi đủ tất cả:

- [ ] Bám đúng thiết kế Stitch (bố cục, chữ, icon, màu, bo góc).
- [ ] Không hard-code màu / cỡ chữ / chuỗi hiển thị.
- [ ] Có `@Preview`, build qua (`./gradlew assembleDebug` hoặc người dùng xác nhận build trong Android Studio).
- [ ] Không có warning mới do code vừa viết.
- [ ] Không thêm thư viện, không đổi Gradle/Manifest ngoài phạm vi đã duyệt.
- [ ] Không có dữ liệu nhạy cảm trong log.
- [ ] Đã báo cáo theo mẫu ở mục 9.

Nếu không chạy được build hoặc test, PHẢI nói rõ "chưa kiểm chứng". KHÔNG ĐƯỢC khẳng định "đã chạy ổn" khi chưa chạy.

## 9. Mẫu báo cáo khi hoàn thành

```
Đã làm: <tóm tắt 1-2 dòng>
File tạo: <danh sách>
File sửa: <danh sách>
Đã kiểm chứng: <build/preview/test nào đã chạy>
Chưa kiểm chứng / giả định: <liệt kê>
Chỗ lệch so với thiết kế (nếu có): <liệt kê>
Việc cần người dùng quyết định: <liệt kê>
```

## 10. Khi bị mâu thuẫn

Nếu yêu cầu của người dùng mâu thuẫn với file này, PHẢI nêu rõ mâu thuẫn và hỏi người dùng muốn theo bên nào. KHÔNG ĐƯỢC im lặng vi phạm quy định.
