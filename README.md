# Lịch Vạn Niên Việt Nam

Ứng dụng Android **Lịch Vạn Niên Việt Nam** xây dựng bằng **Kotlin + Jetpack Compose + Material 3**, hoạt động hoàn toàn **offline**, tối ưu cho màn hình dọc 9:16 và hỗ trợ giao diện thích ứng trên màn hình lớn.

## Tính năng chính

1. **Màn hình chính (Hôm nay)**
   - Đồng hồ thời gian thực theo múi giờ Việt Nam (`Asia/Ho_Chi_Minh`, UTC+7).
   - Ngày Dương lịch & Âm lịch Việt Nam (hiển thị tháng đủ/thiếu, tháng nhuận, ngày lễ).
   - Thông tin **Can Chi** (Năm, Tháng, Ngày, Giờ hiện tại + Ngũ hành Nạp Âm), **24 Tiết Khí**, **12 Trực** (nên làm / nên tránh), **Ngày Hoàng Đạo / Hắc Đạo**, **Giờ Hoàng Đạo**, **Nhị Thập Bát Tú & Sao Tốt / Sao Xấu**.
   - Dải lịch tuần tương tác cùng danh sách công việc & ghi chú trong tuần.

2. **Lịch tháng Âm – Dương**
   - Lưới lịch tháng hiển thị song song ngày Dương lịch và Âm lịch, đánh dấu ngày có công việc cần làm, xem nhanh thông tin phong thủy của bất kỳ ngày nào.

3. **Ghi chú & Nhắc việc**
   - Thêm, sửa, xóa công việc theo ngày và giờ; lưu cục bộ bằng **Room Database**.
   - Tùy chọn nhắc trước **0 / 5 / 10 / 15 / 30 phút** với công tắc **Nhắc bằng chuông** hoặc thông báo yên lặng.
   - Đánh dấu hoàn thành và lưu lịch sử; công việc chưa hoàn thành được giữ lại lâu dài, không tự động xóa.
   - Lập lịch bằng `AlarmManager` và tự động khôi phục lịch nhắc sau khi khởi động lại điện thoại (`BootCompletedReceiver`).

4. **Hệ thống giao diện & Kiểu chữ**
   - **5 theme thiết kế sẵn** khác biệt rõ ràng: *Sơn Mài Hoàng Kim*, *Sen Hạ Thanh Khiết*, *Ngọc Bích Cổ Điển*, *Thủy Mặc Trầm Mặc*, *Giấy Dó Tối Giản*.
   - Chọn hình nền có sẵn hoặc ảnh cá nhân từ thư viện bằng Android Photo Picker (không cần cấp quyền bộ nhớ rộng).
   - Tùy chỉnh độ phủ mờ nền, độ đặc khung thẻ, màu nhấn, màu chữ, màu thẻ và 4 kiểu khung thông tin.
   - Chọn riêng font **Bookerlam**, **Bookerly**, **Bookerlam Sans** cho từng vùng: **Đồng hồ**, **Tiêu đề**, **Nội dung**, cùng thanh trượt **Kích thước**, **Độ đậm** và **Khoảng cách chữ**.
   - Hỗ trợ **Xem trước trực tiếp** (và phóng to toàn màn hình) trước khi nhấn **Áp dụng giao diện**; lưu bền vững bằng **DataStore Preferences**.

## Yêu cầu môi trường build

- **JDK**: Java 11 trở lên (khuyến nghị JDK 17).
- **Android SDK**: `compileSdk 37`, `minSdk 24`, `targetSdk 37`.
- **Android Studio** (khuyến nghị bản mới nhất hỗ trợ AGP 9.x) hoặc Gradle Wrapper.

## Hướng dẫn build APK

### 1. Build APK Debug bằng dòng lệnh
```bash
./gradlew :app:assembleDebug
```
File APK đầu ra nằm tại:
`app/build/outputs/apk/debug/app-debug.apk`

### 2. Chạy kiểm thử (Unit Test & Robolectric)
```bash
./gradlew :app:testDebugUnitTest
```

### 3. Build APK Release
Cấu hình biến môi trường keystore nếu ký bản phát hành (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) hoặc chỉnh trực tiếp trong Android Studio (**Build > Generate Signed Bundle / APK**):
```bash
./gradlew :app:assembleRelease
```
