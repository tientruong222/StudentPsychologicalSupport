# ARCHITECTURE.md — Kiến trúc app "Hỗ trợ tâm lý sinh viên"

> Nguồn sự thật về cấu trúc dự án. Agent PHẢI tuân theo. Muốn đổi kiến trúc → HỎI chủ dự án và cập nhật file này trước, rồi mới đổi code.
> Ký hiệu: **[ĐÃ CHỐT]** chủ dự án đã quyết · **[ĐỀ XUẤT]** mặc định đề xuất, cần duyệt khi bắt đầu làm · **[CHỜ CHỐT]** chưa quyết, agent KHÔNG ĐƯỢC tự chọn, phải hỏi · **[UI XONG]** màn hình đã có giao diện (dữ liệu giả).

## 1. Tổng quan

- Android, Kotlin, Jetpack Compose, Material 3. Chỉ light theme. **minSdk 26** [ĐÃ CHỐT]. `targetSdk`, phiên bản Kotlin/AGP/Gradle: đối chiếu project hiện có, không tự đổi.
- Package gốc: `com.example.studentpsychologicalsupport`.
- **Single Activity** + Navigation Compose, **MVVM** (state đi xuống, sự kiện đi lên).
- Thiết kế nguồn: Stitch project `1337833832497070666` (20 màn hình mobile, mục 11).
- **Backend: Spring Boot** do nhóm tự làm [ĐÃ CHỐT]. Base path `/api/v1`. Hợp đồng API: **`docs/openapi.json`** (xuất từ Swagger/OpenAPI), là nguồn duy nhất về endpoint và model.
- **Hai vai trò trong một app** [ĐÃ CHỐT]: `STUDENT` và `CONTACT` (người liên hệ an toàn). Mỗi tài khoản chỉ một vai trò; giao diện rẽ nhánh theo vai trò sau đăng nhập.
- **Chiến lược phát triển: Fake-first, Remote-ready** [ĐÃ CHỐT]: hoàn thiện UI và nghiệp vụ bằng FakeRepository; kiến trúc remote chuẩn bị sẵn nhưng không bịa endpoint, method, DTO, mã lỗi hay quy tắc xác thực.

## 2. Cấu trúc thư mục

```
app/src/main/java/com/example/studentpsychologicalsupport/
├── MainActivity.kt              # enableEdgeToEdge(), setContent { Theme { AppNavGraph() } }
├── StudentPsychologicalSupportApp.kt   # @HiltAndroidApp (chỉ khi đã thêm Hilt)
├── navigation/
│   ├── Routes.kt                # route của mọi màn hình, tập trung
│   └── AppNavGraph.kt           # NavHost gốc: AuthGraph → StudentGraph | ContactGraph
├── ui/
│   ├── theme/                   # Color, Type, Shape, Spacing, Theme (XONG, không sửa nếu chưa hỏi)
│   ├── components/              # component dùng lại, stateless
│   └── screens/<feature>/       # XxxScreen.kt (+ @Preview), XxxViewModel.kt, XxxUiState.kt
├── domain/
│   ├── model/                   # Kotlin thuần: User, Role, Appointment, SurveyResult, SafeContact, SosAlert...
│   └── repository/              # interface; KHÔNG chứa implement
├── data/
│   ├── fake/                    # FakeXxxRepository + dữ liệu giả
│   ├── remote/                  # api/ (Retrofit), dto/, mapper/ — chỉ tạo khi nối API, bám docs/openapi.json
│   ├── repository/              # XxxRepositoryImpl: ghép remote (+ local) → domain
│   └── local/                   # token, cài đặt, hàng đợi SOS (mục 8)
├── di/                          # module Hilt (khi đã thêm Hilt)
├── push/AppFirebaseMessagingService.kt   # nhận FCM, tạo notification, gửi token lên server
├── sos/SosAlertWorker.kt        # gửi lại cảnh báo SOS khi có mạng (WorkManager)
└── core/EmergencyContacts.kt    # nơi DUY NHẤT chứa số/đường dây khẩn cấp do chủ dự án cung cấp

app/src/main/res/values/strings.xml   # mọi chuỗi hiển thị (chỉ tiếng Việt)
app/src/test/...                      # unit test (ViewModel, repository, mapper)
app/src/androidTest/...               # UI test Compose
docs/openapi.json                     # hợp đồng API (chủ dự án cung cấp)
```

Thư mục `remote/`, `repository/`, `local/`, `di/`, `push/`, `sos/` chỉ tạo khi bắt đầu làm hạng mục tương ứng và đã được duyệt.

## 3. Quy tắc phụ thuộc (một chiều)

```
ui  ──►  domain  ◄──  data
```

- `domain`: Kotlin thuần, KHÔNG import `android.*`, Compose, Retrofit, Firebase.
- `ui` chỉ biết `domain` (model + interface repository). KHÔNG ĐƯỢC import `data`, `push`, `sos`.
- `data` triển khai interface của `domain`.
- **DI: mục tiêu là Hilt** [ĐỀ XUẤT]. Trước khi thêm: kiểm tra phiên bản Kotlin/AGP/Gradle hiện có và chọn phiên bản Hilt tương thích, KHÔNG nâng cấp hàng loạt khi chưa cần. Nếu Hilt chưa tích hợp thì tiếp tục constructor injection + `ViewModelProvider.Factory` hiện có; có thể giữ cách đó trong lúc chuyển đổi. ViewModel chỉ phụ thuộc interface trong `domain`.
- Không phụ thuộc vòng giữa các `screens/<feature>`; dùng chung thì đưa vào `ui/components` hoặc `domain`.

## 4. Trách nhiệm từng tầng

| Tầng | Làm gì | KHÔNG làm gì |
|---|---|---|
| Screen (Composable) | Hiển thị `UiState`, gọi callback khi người dùng thao tác | Logic nghiệp vụ, gọi repository, giữ state phức tạp |
| ViewModel | Giữ `StateFlow<UiState>`, xử lý sự kiện, gọi repository | Import Compose/`Context`/View, tham chiếu Composable |
| Repository (interface) | Định nghĩa thao tác dữ liệu bằng model `domain` | Chứa chi tiết mạng/DB |
| Fake/Remote Repository | Cung cấp dữ liệu (giả hoặc thật), map DTO → domain | Bị `ui` gọi trực tiếp |

### Quy tắc Fake-first / Remote-ready

- `domain/repository` là hợp đồng duy nhất ViewModel được dùng.
- FakeRepository mô phỏng cả thành công và thất bại để phát triển UI và test. **Fake login chỉ phục vụ development, không phải xác thực thật, không được dùng để truy cập dữ liệu production.** [ĐỀ XUẤT] Binding Fake chỉ tồn tại ở bản debug/dev; bản release KHÔNG chứa đường đăng nhập giả.
- Chỉ chuyển binding từ fake sang remote sau khi endpoint/schema được xác nhận và test tích hợp đạt.
- **Trước khi tạo Retrofit service/DTO** phải xác nhận trong `docs/openapi.json`: HTTP method + path, auth/role, parameters/headers, request schema, response schema, mã lỗi, hành vi token. Thiếu hoặc mơ hồ → HỎI, không đoán.
- DTO nằm ở `data/remote/dto`, mapper đổi sang model `domain`. DTO, annotation Retrofit và kiểu của thư viện mạng KHÔNG ĐƯỢC rò vào `domain` hoặc UI.
- KHÔNG log password, OTP, token, dữ liệu khảo sát, hồ sơ, lịch hẹn, danh bạ an toàn, vị trí. KHÔNG bật HTTP body logging cho luồng nhạy cảm (kể cả bản debug).

## 5. Trạng thái và lỗi

- Mỗi màn hình có `XxxUiState` (immutable; `sealed interface` cho `Loading/Content/Error` khi cần). ViewModel phơi `StateFlow<UiState>`; UI dùng `collectAsStateWithLifecycle()`.
- Sự kiện một lần (điều hướng, snackbar) đi qua kênh sự kiện riêng, KHÔNG nhét vào `UiState` làm cờ tồn tại mãi.
- Mọi thao tác dữ liệu trả kết quả có thể thất bại (`Result` hoặc sealed class). UI luôn có trạng thái lỗi thân thiện; KHÔNG hiện stack trace hay thông báo kỹ thuật của server.
- Trạng thái UI phải sống sót khi xoay màn hình / đổi cấu hình; nội dung nhập dở của form nhạy cảm KHÔNG được ghi ra nơi lưu trữ không mã hóa.

## 6. Điều hướng và vai trò

- Một `NavHost` ở `AppNavGraph.kt`, ba nhánh: `AuthGraph` (đăng nhập, đăng ký, quyền dữ liệu, xác minh người liên hệ), `StudentGraph`, `ContactGraph`.
- Sau đăng nhập thành công, đọc vai trò từ kết quả xác thực, vào đúng nhánh và xóa back stack của `AuthGraph`. Mỗi nhánh có bottom bar riêng.
- Tab sinh viên [ĐỀ XUẤT]: Trang chủ, Lịch hẹn, Khảo sát, Hồ sơ. Tab người liên hệ: **[CHỜ CHỐT]**, agent đối chiếu Stitch và đề xuất, KHÔNG tự suy diễn chức năng.
- Màn hình không tự biết màn hình khác: nhận callback `onNavigateToXxx`, `AppNavGraph` nối lại.
- Vai trò là dữ liệu từ server, KHÔNG suy luận ở client. Màn hình của vai trò này KHÔNG được truy cập được từ vai trò kia (kể cả khi gõ route trực tiếp).
- Đường vào SOS truy cập nhanh từ Trang chủ (theo Stitch).

## 7. Xác thực và đăng ký

- **Sinh viên đăng nhập** bằng MSSV hoặc email trường + mật khẩu (theo màn hình Stitch). Request/response, loại token, refresh/logout, thời hạn: **theo `docs/openapi.json`/backend**, chưa suy diễn.
- **Người liên hệ đăng ký bằng lời mời** của sinh viên: chỉ đăng ký được khi số điện thoại có lời mời còn hạn và OTP khớp mã sinh viên tạo. Nếu số đã có tài khoản: đăng nhập rồi gọi `/api/v1/contacts/me/invitations/accept` (HTTP method và schema xác nhận bằng Swagger; KHÔNG tự đoán endpoint gửi/xác minh OTP hay đăng ký).
- Token hết hạn hoặc 401 → xóa phiên, về `AuthGraph`. 403 → báo không đủ quyền, không đăng xuất. Chi tiết xử lý: **[CHỜ CHỐT]** theo Swagger/backend.
- Đăng xuất: xóa token và dữ liệu cục bộ nhạy cảm, hủy FCM token trên server.

## 8. Dữ liệu cục bộ, cấu hình, bảo mật

- Token: lưu **mã hóa** (Android Keystore + DataStore hoặc giải pháp tương đương được duyệt). KHÔNG dùng `SharedPreferences` thô. [ĐỀ XUẤT; chi tiết **[CHỜ CHỐT]**]
- Hàng đợi cảnh báo SOS offline: lưu tối thiểu, mã hóa, xóa khi gửi xong hoặc hết hạn (thời hạn **[CHỜ CHỐT]**).
- Dữ liệu nhạy cảm (khảo sát, hồ sơ, tiền sử chăm sóc tâm lý, lịch hẹn, danh bạ an toàn, vị trí): không vào log, không gửi bên thứ ba, không lộ ở thông báo trên màn hình khóa.
- Mạng: HTTPS bắt buộc, không bật `usesCleartextTraffic`.
- **Base URL theo môi trường** (dev/test/prod) cấu hình qua Gradle/`BuildConfig` từ `gradle.properties` hoặc `local.properties`; KHÔNG hard-code URL, KHÔNG commit bí mật. [ĐỀ XUẤT; cách làm **[CHỜ CHỐT]**]
- Bản release: bật thu nhỏ/làm rối mã (R8) và `android:allowBackup="false"` cho dữ liệu nhạy cảm [ĐỀ XUẤT, duyệt khi làm].
- Thư viện dự kiến (mỗi cái vẫn phải HỎI TRƯỚC khi thêm): Hilt, Retrofit + OkHttp + converter phù hợp (kotlinx.serialization đề xuất), Firebase Messaging, WorkManager, DataStore, Play Services Location (chỉ khi gửi vị trí). Chỉ thêm converter/service sau khi kiểm tra spec và dependency hiện có.

## 9. Thông báo đẩy (FCM)

- Phạm vi: **làm trong đợt này** [ĐÃ CHỐT theo quyết định mới nhất của chủ dự án; bản ghi cũ "chưa triển khai FCM" đã được thay thế]. Nếu thực tế khác, chủ dự án báo để sửa mục này.
- Thứ tự [ĐỀ XUẤT]: làm sau khi đăng nhập remote chạy được, vì cần phiên đăng nhập để gửi FCM token lên server.
- Gửi FCM token khi đăng nhập và khi `onNewToken`. Notification channel riêng, mức ưu tiên cao cho cảnh báo SOS. Android 13+ xin quyền `POST_NOTIFICATIONS` lúc chạy, đúng thời điểm cần.
- Nội dung thông báo trên màn hình khóa: tối thiểu, không lộ thông tin nhạy cảm.
- `google-services.json` do chủ dự án cung cấp.

## 10. SOS (ưu tiên an toàn cao nhất)

SOS gồm **hai hành động độc lập** [ĐÃ CHỐT]:

1. **Gọi điện** tới đường dây hỗ trợ/người liên hệ: luôn dùng được, KHÔNG phụ thuộc mạng, server hay việc gửi cảnh báo. Cơ chế: `ACTION_DIAL` hay `ACTION_CALL` (cần quyền `CALL_PHONE`) → **[CHỜ CHỐT]**; mặc định đề xuất `ACTION_DIAL`.
2. **Gửi cảnh báo** lên server để thông báo phòng tham vấn và mạng lưới người liên hệ.
   - **Vị trí chỉ gửi sau khi sinh viên đồng ý** [ĐÃ CHỐT]. Đồng ý một lần (trong cài đặt, rút lại được) hay mỗi lần bấm → **[CHỜ CHỐT]**. Chưa đồng ý thì không xin quyền vị trí âm thầm và không gửi vị trí.
   - **Mất mạng** [ĐÃ CHỐT]: vẫn gọi được; cảnh báo xếp hàng và tự gửi lại khi có mạng (`SosAlertWorker`, ràng buộc cần mạng, có thử lại).
   - UI PHẢI hiển thị đúng trạng thái: đã gửi / đang chờ gửi / thất bại. KHÔNG hiện "đã gửi" khi chưa gửi.

**Kích hoạt trên Trang chủ:** nhấn giữ 3 giây (theo Stitch). Giữ đúng hành vi này; có phản hồi tiến trình rõ ràng và rung nhẹ. Phương án thay thế cho người dùng TalkBack/khó giữ: **[CHỜ CHỐT]**, agent không tự thêm.

**Ánh xạ trạng thái ↔ màn hình Stitch:**

| Màn hình | Khi nào | Lưu ý |
|---|---|---|
| `sossent` | Server xác nhận đã nhận cảnh báo | Chỉ hiện khi thật sự đã gửi thành công |
| `sosfailed` | Chưa gửi được (mất mạng/lỗi) | Hiện hotline bấm gọi ngay. Cảnh báo được xếp hàng tự gửi lại, nên chữ trên màn hình PHẢI nói đúng điều này: nội dung **[CHỜ CHỐT]** |
| `sosoffhours` | Ngoài giờ phục vụ của phòng tâm lý | Hiện giờ trực + hotline. Có vẫn gửi cảnh báo tới người liên hệ không → **[CHỜ CHỐT]** |

- Số/đường dây (kể cả 115 và đường dây nóng quốc gia xuất hiện trong thiết kế) chỉ được điền vào `core/EmergencyContacts.kt` sau khi **chủ dự án xác nhận**. Agent KHÔNG tự điền từ trí nhớ.
- Phía người liên hệ: nhận cảnh báo qua FCM, mở `emergencyalert` (hiện vị trí/trạng thái nếu có, nút gọi cấp cứu/phòng tham vấn) và `alerts`.

## 11. Danh mục 20 màn hình (6 module)

Vai trò: **S** = STUDENT, **C** = CONTACT. Cột "TT" là trạng thái.

### Module 1: Xác thực & khởi tạo
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 1.1 | Đăng nhập | `login` | Chung | UI XONG | MSSV/email trường + mật khẩu; dẫn sang đăng ký, quên mật khẩu hoặc xác minh người liên hệ |
| 1.2 | Đăng ký tài khoản | `register` | S | UI XONG | MSSV, email trường (`@...edu.vn`), callout quy định |
| 1.3 | Quyền sử dụng dữ liệu | `dataprivacy` | Chung | UI XONG | Chính sách riêng tư, cam kết bảo mật dữ liệu sức khỏe tinh thần |
| 1.4 | Quên mật khẩu | `forgotpassword` | S | UI XONG | Nhập MSSV & email trường cấp, gửi mã xác thực OTP |
| 1.5 | Xác thực OTP - Quên mật khẩu | `verifyotp` | S | UI XONG | 6 ô OTP auto-focus, đếm ngược hiệu lực 5 phút, gửi lại mã |
| 1.6 | Đặt lại mật khẩu mới | `resetpassword` | S | UI XONG | Mật khẩu mới, xác nhận, tùy chọn đăng xuất khỏi tất cả thiết bị khác |

### Module 2: Không gian chính của sinh viên
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 2.1 | Trang chủ | `home` | S | UI XONG | SOS giữ 3 giây, thẻ lịch hẹn sắp tới, 4 nút nhanh, bottom bar |
| 2.2 | Hồ sơ | `profile` | S | UI XONG | Thẻ tiếp nhận & chuyên viên phụ trách, hướng dẫn tham vấn chia sẻ, bottom bar |
| 2.3 | Hồ sơ sinh viên | `studentdetail` | S | UI XONG | Thông tin cá nhân, khoa/viện/lớp, ghi chú tiền sử tâm lý (bảo mật cao, không log), đăng xuất |

### Module 3: Tham vấn & hỗ trợ
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 3.1 | Lịch hẹn | `appointments` | S | UI XONG | Hai tab "Sắp tới"/"Đã qua", badge trạng thái 3 loại, đề nghị đổi, hủy lịch, xem hướng dẫn |
| 3.2 | Đặt lịch tham vấn | `booking` | S | UI XONG | Chọn chuyên viên, chọn ngày T2-T6, lưới suất giờ (gạch ngang suất đã đặt), AppTextArea lý do |
| 3.3 | Gửi yêu cầu hỗ trợ | `supportrequest` | S | UI XONG | 4 nhóm vấn đề qua Radio, AppTextArea mô tả, banner cảnh báo SOS, nút gửi |
| 3.4 | Yêu cầu đã gửi | `requestsent` | S | UI XONG | Danh sách yêu cầu có đủ 3 trạng thái badge, nút gửi yêu cầu mới, bottom bar |

### Module 4: Khảo sát tâm lý
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 4.1 | Khảo sát cơ bản | `survey` | S | UI XONG | Dữ liệu nhạy cảm |
| 4.2 | Kết quả khảo sát | `surveyresult` | S | UI XONG | Hiển thị điểm và mức độ theo nội dung do chủ dự án cung cấp; KHÔNG tự chẩn đoán hay tự viết lời khuyên |

### Module 5: Mạng lưới an toàn & người liên hệ
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 5.1 | Người liên hệ an toàn | `safecontacts` | S | UI XONG | Quản lý danh bạ người được ủy quyền |
| 5.2 | Thêm người liên hệ | `addcontact` | S | UI XONG | SĐT, mối quan hệ, phát lời mời |
| 5.3 | Xác minh người liên hệ | `verifycontact` | C | UI XONG | Nhập OTP/xác nhận lời mời (mục 7) |
| 5.4 | Danh sách cảnh báo | `alerts` | C | UI XONG | Theo dõi cảnh báo từ sinh viên liên kết; bổ sung nút Đăng xuất và nút về trang đăng nhập |
| 5.5 | Yêu cầu liên hệ khẩn | `emergencyalert` | C | UI XONG | Khi sinh viên kích hoạt SOS; bổ sung thẻ xem trước bản đồ vị trí GPS và mở bản đồ |

### Module 6: Tình huống khẩn cấp (từ nút SOS)
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 6.1 | SOS đã gửi | `sossent` | S | XONG | Xem mục 10 |
| 6.2 | SOS chưa gửi được | `sosfailed` | S | XONG | Xem mục 10 |
| 6.3 | SOS ngoài giờ phục vụ | `sosoffhours` | S | XONG | Xem mục 10 |

### Module 7: Màn hình bổ sung & Cài đặt hệ thống (Bổ sung từ Stitch)
| # | Màn hình | Route | Vai trò | TT | Ghi chú |
|---|---|---|---|---|---|
| 7.1 | Thông tin cá nhân | `personalinfo` | S | XONG | Nối từ studentdetail (onPersonalInfoClick), xem read-only & bấm sửa SĐT, email, địa chỉ |
| 7.2 | Đổi mật khẩu | `changepassword` | S | XONG | Nối từ studentdetail (onChangePasswordClick), thanh đo độ mạnh 3 mức, form tối ưu |
| 7.3 | Cài đặt người liên hệ an toàn | `contactsettings` | S | XONG | Nối từ safecontacts, tùy chỉnh quyền chi tiết (SOS, cuộc gọi khẩn, vị trí, hủy liên kết) |
| 7.4 | Cài đặt quyền chia sẻ vị trí khẩn cấp | `locationsettings` | S | XONG | Master GPS toggle & 3 chế độ riêng tư (SOS_ONLY, APPOINTMENT_CHECKIN, NEVER) |
| 7.5 | Trạng thái hệ thống & Lỗi kết nối | `networkerror` | S / C | XONG | Giao diện tinh gọn lỗi kết nối máy chủ, nút thử lại kết nối & về trang chủ, hotline khẩn |

Module 7 đã hoàn thành đầy đủ: Model domain (`SettingsModels.kt`), Interface Repository (`SettingsRepository.kt`), Fake Repository (`FakeSettingsRepository.kt` mô phỏng đầy đủ thành công/lỗi và phân quyền), chuỗi văn bản trong `strings.xml`, wire navigation trong `AppNavGraph.kt`, và bộ Unit Test ViewModel 100% xanh.

## 12. Kiểm thử [ĐÃ CHỐT]

- **Unit test ViewModel** (JUnit, coroutines test, repository giả): trạng thái chính (Loading/Content/Error) và sự kiện quan trọng. Thêm test repository và mapper khi nối API.
- **UI test Compose** cho luồng chính và SOS: đăng nhập, rẽ nhánh theo vai trò, xem lịch hẹn, kích hoạt SOS (gọi điện + cảnh báo), trạng thái offline/hàng đợi.
- **Kiểm thử tích hợp API** sau khi nối remote.
- Luồng SOS vẫn PHẢI thử thủ công trên máy thật (gọi điện, FCM, mất mạng, từ chối quyền, ngoài giờ).
- Chỉ viết test khi chức năng chạy được. KHÔNG làm yếu hay xóa test để "xanh".

## 13. Ràng buộc đặc thù của app

- Số/đường dây khẩn cấp và nội dung tâm lý chỉ do chủ dự án cung cấp, tập trung ở `core/EmergencyContacts.kt` và `strings.xml`. Xem `AGENTS.md` mục 5.
- Giọng văn: nhẹ nhàng, không phán xét, không chẩn đoán.
- Khả năng truy cập: `contentDescription` đầy đủ, vùng chạm ≥ 48dp, tương phản chữ đạt chuẩn, không chỉ dùng màu để truyền đạt trạng thái (badge luôn kèm chữ).
- Ngôn ngữ ứng dụng: tiếng Việt (chuỗi trong `strings.xml`).

## 14. Còn chờ chốt

- [ ] Sinh viên đồng ý chia sẻ vị trí: một lần trong cài đặt hay mỗi lần bấm SOS.
- [ ] Gọi điện SOS: `ACTION_DIAL` hay `ACTION_CALL`.
- [ ] Ngoài giờ phục vụ (`sosoffhours`): có vẫn gửi cảnh báo tới người liên hệ không.
- [ ] Nội dung chữ màn `sosfailed` cho đúng cơ chế "xếp hàng và tự gửi lại".
- [ ] Thời hạn giữ cảnh báo SOS trong hàng đợi offline.
- [ ] Danh sách đường dây hỗ trợ thật cho `EmergencyContacts.kt` (kể cả xác nhận số 115 và đường dây nóng quốc gia trong thiết kế).
- [ ] Phương án thay thế cho thao tác giữ 3 giây (TalkBack/khó giữ).
- [ ] Cơ chế xác thực thực tế: loại token, response đăng nhập, thời hạn, refresh/logout, header, xử lý 401/403 (theo Swagger/backend).
- [ ] Cơ chế lưu token an toàn và chính sách mã hóa dữ liệu nhạy cảm khi lưu cục bộ/truyền mạng.
- [ ] Base URL theo môi trường và cách cấu hình trong Gradle/`BuildConfig`.
- [ ] Danh sách tab bottom bar và chức năng vai trò người liên hệ (đối chiếu Stitch).
- [ ] Các màn hình ngoài danh sách (hồ sơ người liên hệ, cài đặt đồng ý vị trí, màn hình lỗi chung).
- [ ] Hợp đồng API/quy tắc nghiệp vụ cho lịch hẹn, khảo sát, hồ sơ, danh bạ an toàn nếu chưa có trong Swagger.
- [ ] Duyệt đề xuất thư viện: Hilt, Retrofit + OkHttp + converter, WorkManager, DataStore + mã hóa Keystore.

## 15. Quy trình thay đổi tài liệu này

Agent KHÔNG ĐƯỢC tự sửa `ARCHITECTURE.md`. Khi thấy tài liệu thiếu hoặc sai so với thực tế, agent đề xuất thay đổi trong báo cáo, chủ dự án duyệt rồi mới cập nhật.
