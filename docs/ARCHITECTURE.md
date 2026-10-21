# ARCHITECTURE.md — Kiến trúc app "Hỗ trợ tâm lý sinh viên"

> Tài liệu này là nguồn sự thật về cấu trúc dự án. Agent PHẢI tuân theo. Muốn đổi kiến trúc → HỎI chủ dự án và cập nhật file này trước, rồi mới đổi code.
> Mục đánh dấu **[CHỜ CHỐT]** là chỗ chưa quyết định: agent KHÔNG ĐƯỢC tự chọn.

## 1. Tổng quan

- Nền tảng: Android, Kotlin, Jetpack Compose, Material 3. Chỉ light theme.
- Mô hình: **Single Activity** + Navigation Compose, kiến trúc **MVVM** (UDF: state đi xuống, sự kiện đi lên).
- Thiết kế nguồn: Stitch project `1337833832497070666` (20 màn hình mobile).
- Giai đoạn hiện tại: dựng giao diện với **dữ liệu giả**. Chưa nối backend.
- Package gốc: `com.example.studentpsychologicalsupport`.

## 2. Cấu trúc thư mục

```
app/src/main/java/com/example/studentpsychologicalsupport/
├── MainActivity.kt              # enableEdgeToEdge(), setContent { Theme { AppNavGraph() } }
├── navigation/
│   ├── Routes.kt                # hằng số/route type-safe cho mọi màn hình
│   └── AppNavGraph.kt           # NavHost, nối màn hình với nhau
├── ui/
│   ├── theme/                   # Color, Type, Shape, Spacing, Theme (ĐÃ XONG, không sửa nếu chưa hỏi)
│   ├── components/              # component dùng lại, stateless (nút, ô nhập, thẻ, badge, thanh trên/dưới)
│   └── screens/
│       └── <feature>/           # ví dụ: login/, home/, appointments/, sos/, survey/
│           ├── XxxScreen.kt     # Composable (stateless phần hiển thị + @Preview)
│           ├── XxxViewModel.kt
│           └── XxxUiState.kt
├── domain/
│   ├── model/                   # data class thuần Kotlin (Appointment, SurveyResult, SafeContact...)
│   └── repository/              # interface (AppointmentRepository...). KHÔNG chứa implement
├── data/
│   ├── fake/                    # FakeXxxRepository + dữ liệu giả (giai đoạn hiện tại)
│   └── remote/ , local/         # [CHỜ CHỐT] chỉ tạo khi bắt đầu nối backend / lưu cục bộ
└── core/
    └── EmergencyContacts.kt     # nơi DUY NHẤT chứa số/đường dây khẩn cấp do chủ dự án cung cấp

app/src/main/res/values/strings.xml   # mọi chuỗi hiển thị
```

## 3. Quy tắc phụ thuộc (một chiều)

```
ui  ──►  domain  ◄──  data
```

- `domain` là Kotlin thuần: KHÔNG import `android.*`, Compose, Retrofit hay bất kỳ thư viện framework nào.
- `ui` chỉ biết `domain` (model + interface repository). KHÔNG ĐƯỢC import gì từ `data`.
- `data` triển khai các interface của `domain`.
- Gắn repository vào ViewModel: đề xuất **Hilt** cho kiến trúc mục tiêu. Agent phải kiểm tra phiên bản Kotlin/AGP/Gradle hiện có và thêm dependency tương thích; không nâng cấp hàng loạt khi chưa cần. Nếu Hilt chưa được tích hợp, tiếp tục dùng constructor injection và `ViewModelProvider.Factory` hiện có. ViewModel chỉ phụ thuộc interface trong `domain`, không import `data`.
- Không có phụ thuộc vòng giữa các package `screens/<feature>`; dùng chung thì đưa vào `ui/components` hoặc `domain`.

## 4. Trách nhiệm từng tầng

| Tầng | Làm gì | KHÔNG làm gì |
|---|---|---|
| Screen (Composable) | Hiển thị `UiState`, gọi callback khi người dùng thao tác | Logic nghiệp vụ, gọi repository, giữ state phức tạp |
| ViewModel | Giữ `StateFlow<UiState>`, xử lý sự kiện, gọi repository | Import Compose/`Context`/View, tham chiếu Composable |
| Repository (interface) | Định nghĩa thao tác dữ liệu bằng model `domain` | Chứa chi tiết mạng/DB |
| Fake/Remote Repository | Cung cấp dữ liệu (giả hoặc thật) | Bị `ui` gọi trực tiếp |

### Quy tắc Fake-first / Remote-ready

- `domain/repository` là hợp đồng duy nhất mà ViewModel được phép sử dụng; `ui` không import `data/fake` hoặc `data/remote`.
- FakeRepository mô phỏng thành công/thất bại để phát triển UI và test. Fake login chỉ phục vụ development, không phải xác thực thật và không được dùng để truy cập dữ liệu production.
- RemoteRepository triển khai cùng interface domain. Chỉ chuyển binding từ fake sang remote sau khi endpoint/schema được xác nhận và test tích hợp đạt.
- Trước khi tạo Retrofit service/DTO, xác nhận tối thiểu: HTTP method/path, auth/role, parameters/headers, request schema, response schema, mã lỗi và hành vi token liên quan.
- DTO thuộc `data/remote/dto`; mapper chuyển DTO sang domain model. Không để DTO, Retrofit annotation hoặc kiểu của thư viện mạng rò rỉ vào `domain` hoặc UI.
- Không log password, OTP, token, dữ liệu khảo sát, hồ sơ, lịch hẹn hoặc danh bạ an toàn. Không bật HTTP body logging cho luồng nhạy cảm.
- Chưa triển khai FCM trong giai đoạn hiện tại.


## 5. Luồng dữ liệu và trạng thái

- Mỗi màn hình có một `XxxUiState` (data class, immutable). Nếu có nhiều trạng thái loại trừ nhau thì dùng `sealed interface` (ví dụ `Loading` / `Content` / `Error`).
- ViewModel phơi ra `val uiState: StateFlow<XxxUiState>`; UI dùng `collectAsStateWithLifecycle()`.
- Sự kiện một lần (điều hướng, snackbar): ViewModel phát qua cơ chế sự kiện riêng, UI xử lý rồi thôi. KHÔNG nhét vào `UiState` làm cờ tồn tại mãi.
- Lỗi: mọi thao tác dữ liệu trả về kết quả có thể thất bại (`Result` hoặc sealed class). UI luôn có trạng thái lỗi thân thiện, không hiện stack trace.

## 6. Điều hướng

- Một `NavHost` duy nhất trong `AppNavGraph.kt`. Route khai báo tập trung trong `Routes.kt`.
- Màn hình không tự biết màn hình khác: nhận callback `onNavigateToXxx` qua tham số, `AppNavGraph` nối lại.
- Thanh điều hướng dưới (bottom bar) dùng cho các tab chính. Đề xuất cho Sinh viên: Trang chủ, Lịch hẹn, Khảo sát, Hồ sơ. Danh sách tab của Người liên hệ chưa chốt; agent phải đối chiếu thiết kế Stitch, không tự suy diễn chức năng.
- Nút/đường vào SOS PHẢI truy cập được nhanh từ màn hình chính. Vị trí chính xác theo thiết kế Stitch.

## 7. Danh mục màn hình theo Module & Flow nghiệp vụ (20 màn hình từ Stitch)

Toàn bộ 20 màn hình mobile trong Stitch project `1337833832497070666` được phân loại thành 6 module chức năng và luồng trải nghiệm (user flow) gắn kết, giúp phát triển và kiểm thử liền mạch:

### Module 1: Xác thực & Khởi tạo (Authentication & Onboarding Flow)
*Luồng tiếp cận và định danh tài khoản dành cho Sinh viên và Người liên hệ:*
- **1.1 — Đăng nhập (`login`)** — [ĐÃ XONG]: Form đăng nhập MSSV/Email trường + mật khẩu; hỗ trợ dẫn hướng sang Đăng ký hoặc Xác minh người liên hệ.
- **1.2 — Đăng ký tài khoản (`register`)** — [ĐÃ XONG]: Form đăng ký dành cho sinh viên, nhập MSSV và email trường (`@...edu.vn`), callout ghi chú quy định.
- **1.3 — Quyền sử dụng dữ liệu (`dataprivacy`)** — [ĐÃ XONG]: Giới thiệu chính sách quyền riêng tư, cam kết bảo mật dữ liệu sức khỏe tinh thần theo quy chuẩn nhà trường.

### Module 2: Không gian chính của Sinh viên (Student Core & Hub)
*Trung tâm điều phối các hoạt động chính và thông tin cá nhân:*
- **2.1 — Trang chủ (`home`)** — [ĐÃ XONG]: Khối SOS trung tâm (nhấn giữ 3s), thẻ lịch hẹn sắp tới, 4 nút tác vụ nhanh, thanh điều hướng đáy.
- **2.2 — Hồ sơ (`profile`)**: Tổng quan tài khoản sinh viên, cài đặt thông báo, liên kết đến hồ sơ chi tiết và chính sách riêng tư.
- **2.3 — Cá nhân - Hồ sơ sinh viên (`studentdetail`)**: Xem và cập nhật thông tin cá nhân chuyên sâu, khoa/viện, ghi chú tiền sử chăm sóc tâm lý.

### Module 3: Tham vấn & Hỗ trợ (Consultation & Support Request Flow)
*Luồng đặt lịch gặp chuyên viên tâm lý hoặc gửi yêu cầu trợ giúp phi khẩn cấp:*
- **3.1 — Lịch hẹn (`appointments`)**: Danh sách lịch hẹn tham vấn đã đặt, chia 2 tab "Sắp tới" và "Đã qua", badge trạng thái (xác nhận/chờ duyệt/hoàn thành).
- **3.2 — Đặt lịch tham vấn (`booking`)**: Luồng chọn ngày/giờ, chọn chuyên viên tư vấn, hình thức gặp (trực tiếp tại phòng tham vấn hoặc online).
- **3.3 — Gửi yêu cầu hỗ trợ (`supportrequest`)**: Biểu mẫu trình bày khó khăn và nguyện vọng trợ giúp cho các vấn đề tâm lý/học tập thông thường.
- **3.4 — Yêu cầu đã gửi (`requestsent`)**: Màn hình thông báo tiếp nhận yêu cầu hỗ trợ thành công, dự kiến thời gian phản hồi và hướng dẫn theo dõi.

### Module 4: Đánh giá & Khảo sát tâm lý (Psychological Assessment Flow)
*Luồng tự đánh giá và theo dõi sức khỏe tinh thần định kỳ:*
- **4.1 — Khảo sát cơ bản (`survey`)**: Bộ câu hỏi trắc nghiệm tâm lý/stress chuẩn hóa (dữ liệu nhạy cảm, lưu ý bảo mật cao).
- **4.2 — Kết quả khảo sát (`surveyresult`)**: Trực quan hóa điểm số, phân loại mức độ (bình thường, nhẹ, trung bình, cần trợ giúp), lời khuyên và liên kết đặt lịch khi cần.

### Module 5: Mạng lưới an toàn & Người liên hệ (Safe Contacts & Support Network)
*Luồng quản lý người thân/bạn bè hỗ trợ và không gian dành riêng cho Người liên hệ:*
- **5.1 — Người liên hệ an toàn (`safecontacts`)**: Sinh viên quản lý danh bạ những người được ủy quyền nhận thông báo khi có sự cố.
- **5.2 — Thêm người liên hệ (`addcontact`)**: Biểu mẫu nhập số điện thoại, mối quan hệ và phát lời mời xác minh liên kết.
- **5.3 — Người liên hệ – Xác minh (`verifycontact`)**: Màn hình dành cho Người liên hệ nhập mã OTP/xác thực lời mời từ sinh viên.
- **5.4 — Danh sách cảnh báo (`alerts`)**: Giao diện dành cho Người liên hệ theo dõi các thông báo hoặc sự kiện cần trợ giúp từ sinh viên liên kết.
- **5.5 — Cảnh báo - Yêu cầu liên hệ khẩn (`emergencyalert`)**: Màn hình báo động khi sinh viên kích hoạt khẩn cấp, cung cấp thông tin vị trí/trạng thái và nút gọi cấp cứu/phòng tham vấn.

### Module 6: Xử lý tình huống khẩn cấp (Crisis & Emergency SOS Flow)
*Luồng khẩn cấp kích hoạt từ nút SOS trên Trang chủ:*
- **6.1 — Yêu cầu khẩn cấp - Đã gửi yêu cầu SOS (`sossent`)**: Xác nhận tín hiệu SOS đã phát tới phòng tham vấn và mạng lưới an toàn; hướng dẫn sinh viên giữ bình tĩnh.
- **6.2 — SOS - Chưa gửi được (`sosfailed`)**: Kịch bản lỗi mạng hoặc sự cố kết nối; lập tức hiển thị số hotline khẩn cấp để sinh viên bấm gọi trực tiếp.
- **6.3 — SOS - Ngoài giờ phục vụ (`sosoffhours`)**: Thông báo thời gian trực của phòng tâm lý trường kèm hotline y tế/cấp cứu 115 hoặc đường dây nóng quốc gia 24/7.


## 8. Ràng buộc đặc thù của app

- Số/đường dây khẩn cấp và nội dung tâm lý chỉ do chủ dự án cung cấp, tập trung ở `core/EmergencyContacts.kt` và `strings.xml`. Xem `AGENTS.md` mục 5.
- Màn hình SOS: hành động gọi khẩn cấp không phụ thuộc mạng hoặc dữ liệu đã tải; kiểm thử trên máy thật.
- Dữ liệu nhạy cảm (khảo sát, hồ sơ, lịch hẹn, danh bạ an toàn) không vào log, không gửi bên thứ ba. Khi lưu cục bộ hoặc truyền mạng: **[CHỜ CHỐT]** cơ chế mã hóa và xác thực.
- Giọng văn: nhẹ nhàng, không phán xét, không chẩn đoán.

## 9. Mốc kỹ thuật chưa quyết định

- [x] Backend: Spring Boot do nhóm tự phát triển và cung cấp API. Swagger/OpenAPI đã bật; cần lấy spec để xác nhận hợp đồng trước khi triển khai endpoint Android.
- [x] Chiến lược phát triển khi API chưa đầy đủ: **Fake-first, Remote-ready**. Tiếp tục hoàn thiện UI/nghiệp vụ bằng FakeRepository; chuẩn bị kiến trúc remote nhưng không bịa endpoint, HTTP method, DTO, mã lỗi hoặc quy tắc xác thực.
- [x] Vai trò ứng dụng: một app Android phục vụ Sinh viên và Người liên hệ an toàn. UI/điều hướng phải thể hiện đúng vai trò; dữ liệu mock không được coi là xác thực thật.
- [x] Đăng nhập Sinh viên: dùng MSSV hoặc email trường theo yêu cầu sản phẩm. Request/response, loại token, refresh/logout và quy tắc xác thực thực tế phải theo Swagger/Backend.
- [x] Đăng ký Người liên hệ: chỉ đăng ký khi số điện thoại có lời mời còn hạn và OTP khớp mã sinh viên đã tạo lời mời. Nếu số điện thoại đã có tài khoản, yêu cầu đăng nhập rồi chấp nhận lời mời tại `/api/v1/contacts/me/invitations/accept`; **HTTP method và schema phải xác nhận bằng Swagger**, không tự suy diễn endpoint gửi/xác minh OTP hoặc đăng ký.
- [x] FCM: chưa triển khai trong giai đoạn hiện tại; không cần gửi hoặc yêu cầu FCM token ở luồng hiện tại.
- [x] DI: đề xuất Hilt; kiểm tra cấu hình và phiên bản hiện có trước khi thêm dependency. Có thể giữ manual injection hiện tại trong lúc chuyển đổi.
- [x] Thư viện mạng mục tiêu: đề xuất Retrofit + OkHttp. Chỉ thêm converter và API service phù hợp sau khi kiểm tra spec và dependency hiện tại.
- [ ] **[CHỜ CHỐT]** Base URL theo môi trường development/test/production và cách cấu hình trong Gradle/BuildConfig. Không hardcode URL giả hoặc bí mật.
- [ ] **[CHỜ CHỐT]** Cơ chế xác thực thực tế: loại token, response đăng nhập, thời hạn, refresh/logout, header và xử lý 401/403; xác nhận theo Swagger/Backend.
- [ ] **[CHỜ CHỐT]** Cơ chế lưu token an toàn và chính sách mã hóa dữ liệu nhạy cảm khi lưu cục bộ/truyền mạng.
- [ ] **[CHỜ CHỐT]** `minSdk` / `targetSdk` và phiên bản Kotlin/AGP/Gradle thực tế; đối chiếu project trước khi thêm dependency.
- [ ] **[CHỜ CHỐT]** Danh sách bottom navigation và quyền/chức năng cụ thể của vai trò Người liên hệ theo thiết kế Stitch.
- [ ] **[CHỜ CHỐT]** Chiến lược kiểm thử chi tiết: unit test ViewModel/repository/mapper, kiểm thử tích hợp API và UI test cho luồng SOS.
- [ ] **[CHỜ CHỐT]** Hợp đồng API/schema và quy tắc nghiệp vụ cho lịch hẹn, khảo sát, hồ sơ và danh bạ an toàn nếu chưa có trong Swagger/tài liệu sản phẩm.

## 10. Quy trình thay đổi tài liệu này

Agent KHÔNG ĐƯỢC tự sửa `ARCHITECTURE.md`. Khi thấy tài liệu thiếu hoặc sai so với thực tế, agent đề xuất thay đổi trong báo cáo, chủ dự án duyệt rồi mới cập nhật.
