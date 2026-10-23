# Student Psychological Support Design System (design.md)

Tài liệu quy chuẩn phong cách thiết kế giao diện (Design System & Style Guide) dành cho ứng dụng **Hỗ trợ tâm lý sinh viên** (*Student Psychological Support*).  
Tài liệu này được thiết kế chuẩn hóa để cung cấp ngữ cảnh, token và quy tắc hiển thị cho **Stitch AI** khi sinh thêm các màn hình bổ sung nhằm bảo đảm tính nhất quán 100% về thị giác, bố cục và trải nghiệm người dùng (UX).

---

## 1. Triết lý thiết kế & Định vị cảm xúc (Design Principles)

1. **Thấu cảm & Trấn an (Calming & Empathetic)**: Giao diện tạo cảm giác an toàn, xoa dịu lo âu, không phán xét, không gây cảm giác áp lực hay bệnh lý hóa tâm trạng của sinh viên.
2. **Sáng sủa, Tinh giản (Clean & Minimalist Light Theme)**: Chỉ sử dụng **Light Theme** (nền sáng xanh ngọc dịu `#F8FAF9`). Tuyệt đối **KHÔNG** dùng Dark Theme hoặc màu đen u ám.
3. **Minh bạch & Bảo mật (Privacy First)**: Mọi dữ liệu cá nhân, tiền sử, khảo sát và người liên hệ đều được thể hiện với sự tôn trọng tuyệt đối quyền riêng tư.
4. **Luôn có lối thoát an toàn (Safe Escape Hatch)**: Mọi chức năng khẩn cấp (SOS, Hotline, Cấp cứu 115) đều có điểm nhấn trực quan nổi bật, rõ ràng và có cơ chế chống bấm nhầm (Press & Hold hoặc hộp thoại xác nhận).

---

## 2. Hệ thống màu sắc (Color Tokens)

Mọi màu sắc phải dùng chính xác mã hex sau, không pha tạp màu ngẫu nhiên:

### 2.1 Màu thương hiệu chính (Core Brand)
- **Primary Teal**: `#1E564F` — Màu chủ đạo trên thanh điều hướng, nút chính (CTA), tiêu đề lớn và tab hoạt động. Đại diện cho sự bình tĩnh, cân bằng và tin cậy.
- **Primary Hover / Deep Teal**: `#16403A` — Trạng thái hover/pressed của nút bấm.
- **Teal Light / Tint**: `#E6F0EE` — Nền icon, container chứa thông tin nổi bật nhẹ.
- **Text Primary (Deep Dark Teal)**: `#111918` — Màu chữ tiêu đề chính, độ tương phản cao, dễ đọc.
- **Text Muted (Slate Slate)**: `#556360` — Chữ phụ chú, mô tả, nhãn phụ, ngày tháng.

### 2.2 Màu khẩn cấp & Cảnh báo (Emergency & Accent)
- **Terracotta (Đỏ gạch đất / SOS)**: `#BA3814` — Dành riêng cho nút kích hoạt SOS khẩn cấp, badge trạng thái lỗi hoặc nguy cấp. Không dùng màu đỏ tươi chói gắt gây hoảng loạn.
- **Terracotta Light (Nền SOS nhạt)**: `#F9ECE7` — Nền hộp cảnh báo nguy cơ tức thì hoặc viền card khẩn cấp.

### 2.3 Nền & Thẻ (Background & Surface)
- **App Background**: `#F8FAF9` — Màu nền toàn bộ màn hình (xám ngọc siêu nhạt).
- **Surface / Card White**: `#FFFFFF` — Màu nền các khối thẻ nội dung (Card).
- **Surface Variant**: `#F4F6F5` — Nền các ô phụ, hộp tóm tắt phụ.
- **Card Border**: `#E4EAE7` — Viền mảnh 1dp cho toàn bộ Card và ô nhập liệu.
- **Card Border Muted**: `#CFD8D6` — Viền phân cách nhẹ.

### 2.4 Trạng thái chức năng (Status & Badges)
- **Đã tiếp nhận / Xác nhận (Confirmed / Success)**: Nền `#DCF0EA`, chữ `#1B4B42`.
- **Chờ tiếp nhận / Cảnh báo (Pending / Warning)**: Nền `#FEF3C7`, chữ `#92400E`, viền `#FDE68A`.
- **Đã hoàn tất / Trước đây (Completed / Neutral)**: Nền `#F3F4F6`, chữ `#4B5563`.
- **Hộp thông tin / Callout (Info Callout)**: Nền `#E9EFF8`, chữ `#294364`, viền `#DAE4F2`.
- **Link Blue (Liên kết hành động)**: `#1C5CB8` — Đường link chuyển hướng hoặc hành động nhỏ.

---

## 3. Kiểu chữ (Typography)

- **Phông chữ chủ đạo**: `Plus Jakarta Sans`, sans-serif hiện đại, nét tròn trịa thân thiện.
- **Thang kích thước quy chuẩn**:
  - **Display Large / SOS**: `32px` / line-height `40px` / Bold (FontWeight 700).
  - **Headline Large (Tiêu đề màn hình)**: `24px` / line-height `32px` / ExtraBold (FontWeight 800) hoặc Bold.
  - **Headline Medium / Section Title**: `20px` / line-height `28px` / Bold (FontWeight 700).
  - **Title Medium / Card Title**: `16px` / line-height `24px` / SemiBold (FontWeight 600).
  - **Body Large (Nội dung chính / Nút bấm)**: `16px` / line-height `24px` / Regular hoặc Medium (FontWeight 400 - 500).
  - **Body Medium (Nội dung thông thường)**: `14px` / line-height `20px` / Regular (FontWeight 400).
  - **Body Small (Phụ chú / Chi tiết)**: `12px` / line-height `16px` / Regular (FontWeight 400).
  - **Label / Badge**: `11px - 12px` / Bold (FontWeight 700) / viết hoa chữ đầu hoặc IN HOA nhẹ.

---

## 4. Khoảng cách, Bo góc & Đổ bóng (Spacing, Shapes & Elevation)

### 4.1 Quy chuẩn khoảng cách (Grid 4/8dp)
- `extraSmall`: 4dp
- `small`: 8dp
- `medium`: 16dp (Padding chuẩn giữa mép màn hình và nội dung)
- `large`: 24dp (Khoảng cách giữa các khối chức năng lớn)
- `extraLarge`: 32dp
- `buttonHeight`: Cố định **48dp** (Bảo đảm chuẩn tiếp cận Accessibility 48x48dp Touch Target).

### 4.2 Bo góc (Border Radii)
- **Nút bấm (Buttons)**: `12dp` bo tròn mềm mại.
- **Ô nhập liệu (Text Fields)**: `12dp` bo tròn.
- **Thẻ nội dung (Cards)**: `16dp` bo góc lớn hiện đại.
- **Hộp thoại (Dialogs) & BottomSheet**: `20dp - 24dp`.
- **Huy hiệu (Badges) & Nút SOS**: `999dp` (Pill shape hoặc Circle hoàn toàn).

### 4.3 Đổ bóng & Viền (Elevation & Border)
- **Thiết kế phẳng nhẹ (Flat with subtle border)**: Không dùng bóng đổ đậm hay hiệu ứng 3D lòe loẹt.
- Mọi thẻ Card đều có viền `1px solid #E4EAE7` trên nền trắng `#FFFFFF`.

---

## 5. Quy chuẩn Component UI (Component Specs)

### 5.1 Thanh tiêu đề trên cùng (Top Back Bar)
- Chiều cao 56dp.
- Nút mũi tên quay lại bên trái dạng Chevron (`M15 19l-7-7 7-7`), vùng bấm tối thiểu 48x48dp.
- Tiêu đề màn hình canh giữa hoặc canh trái, cỡ chữ 18px - 20px, SemiBold.

### 5.2 Nút bấm (Buttons)
- **Primary Button**: Chiều cao 48dp, nền `#1E564F`, chữ trắng `#FFFFFF`, bo góc 12dp, font SemiBold 16px. Trạng thái Loading có vòng xoay tròn trắng.
- **Secondary / Outlined Button**: Chiều cao 48dp, viền 1dp `#E4EAE7` hoặc `#1E564F`, nền trong suốt, bo góc 12dp.
- **Emergency Button**: Chiều cao 48dp, nền đỏ đất `#BA3814`, chữ trắng `#FFFFFF`, bo góc 12dp, font Bold 16px.

### 5.3 Ô nhập liệu (Input & TextArea)
- **Label ngoài phía trên**: Chữ đậm 14px `#111918`, nằm trên ô nhập khoảng cách 8dp.
- **Ô nhập (Single line)**: Chiều cao tối thiểu 48dp - 52dp, viền 1dp `#E4EAE7`, nền trắng, placeholder màu `#556360` nhạt.
- **Ô nhập nhiều dòng (TextArea)**: Chiều cao từ 90dp - 120dp, bo góc 12dp - 16dp.

### 5.4 Thẻ nội dung (Card)
- Nền trắng `#FFFFFF`, viền 1dp `#E4EAE7`, bo góc 16dp, padding trong 16dp.
- Tiêu đề thẻ màu `#111918`, phụ đề hoặc mô tả màu `#556360`.

### 5.5 Khối thông báo / Cảnh báo (Notice Callout)
- Nền vàng hổ phách nhạt `#FEF3C7`, viền `#FDE68A`, bo góc 12dp.
- Biểu tượng chữ `i` trong hình tròn ở góc trái, nội dung chữ nâu sẫm `#92400E` hoặc xanh navy `#294364`.

### 5.6 Huy hiệu trạng thái (Status Badges)
- Dạng Pill (bo tròn 999dp), padding `4px 10px` hoặc `6px 12px`.
- Chữ in đậm 11px - 12px, màu chữ tương phản rõ với màu nền pastel tương ứng.

### 5.7 Thanh điều hướng đáy (Bottom Navigation Bar)
- Chiều cao 64dp, nền trắng viền trên 1dp `#E4EAE7`.
- 4 Tab cố định (dành cho vai trò Sinh viên):
  1. **Trang chủ** (`home`) — Icon ngôi nhà
  2. **Lịch hẹn** (`appointments`) — Icon lịch
  3. **Hồ sơ** (`profile`) — Icon thư mục / hồ sơ chuyên viên
  4. **Cá nhân** (`studentdetail`) — Icon người dùng
- Tab đang kích hoạt tô màu Teal `#1E564F`, tab chưa kích hoạt màu xám `#556360`.

---

## 6. Quy tắc nội dung & Ngôn từ (Copywriting & UX Tone)

1. **Ngôn ngữ**: 100% tiếng Việt chuẩn có dấu, xưng hô tôn trọng ("Bạn", "Chuyên viên", "Sinh viên").
2. **Không kết luận y khoa**: Tuyệt đối không dùng các từ ngữ chẩn đoán ("mắc bệnh", "trầm cảm nặng", "rối loạn tâm thần"). Dùng từ mang tính mô tả ("Khó khăn về cảm xúc", "Mức độ cần hỗ trợ thêm", "Gợi ý trao đổi").
3. **Bảo mật số điện thoại**: Mọi số điện thoại hiển thị của người thân hoặc cá nhân đều che định dạng: `09••••• [3 số cuối]`.
4. **Đường dây nóng chuẩn mực**:
   - Hotline cấp cứu quốc gia: `115`
   - Hotline khẩn cấp của trường: Kết nối qua cấu hình tập trung `EmergencyContacts.CAMPUS_EMERGENCY_PHONE_NUMBER`.

---

## 7. Khung thiết bị mẫu cho Stitch (Device Viewport)

- **Thiết bị mục tiêu**: Mobile Phone (iOS/Android).
- **Kích thước tiêu chuẩn Stitch**: `390px` chiều rộng x `844px` chiều cao (tương đương chuẩn 1x) hoặc `780px` x `1768px` (chuẩn 2x retina).
- Toàn bộ layout dạng cuộn dọc (Vertical Scroll), chừa lề dưới để không bị thanh điều hướng đáy che khuất.
