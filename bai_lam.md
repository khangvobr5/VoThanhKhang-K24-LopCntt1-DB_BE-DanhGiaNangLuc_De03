# Bài làm CinemaBox – Database + Backend

Họ tên: Võ Thanh Khang
Mã sinh viên: PTIT-HCM-057
Lớp: HCM-KS24-CNTT1

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [x] Endpoint GET /api/rooms/{id}
- [x] F1  - [x] F2  - [x] F3  - [x] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có): mã push git lần 1: 3e641fa

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc
Sử dụng khoá ghi PESSIMISTIC_WRITE trên suất chiếu trong transaction đặt vé. Khoá giữ suốt lượt kiểm tra ghế, thanh toán và cập nhật ghế, nên các request cùng suất được xử lý tuần tự và không thể đọc số ghế cũ rồi bán vượt. Kiểm chứng bằng build/test JUnit và kiểm tra dữ liệu sau khi chạy song song.

### Cách bạn hoàn tác khi thanh toán lỗi
Thanh toán được gọi trước khi lưu Booking và trừ ghế, trong cùng một transaction Spring. Khi FakePaymentGateway ném PaymentFailedException, transaction rollback; không tạo vé mới, không đổi available_seats. Test DatVeKhoTest kiểm tra số ghế và số vé CONFIRMED không đổi.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)
- `TuKiemTraTest.apiMauTraVePhim`: API mẫu trả đúng phim id=1.
- `TuKiemTraTest.loiKhongTimThayDungDinhDangChung`: lỗi 404 có format chung.
- `DatVeKhoTest.thanhToanTuChoiThìDuLieuDuocHoanTac`: thanh toán bị từ chối trả 402, ghế và số vé CONFIRMED không thay đổi.

### Nhật ký dùng AI
| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Cách chống overselling khi nhiều request đặt vé cùng suất | Khoá pessimistic và đặt toàn bộ quy trình trong transaction | Giữ, vì phù hợp H2/JPA và đã kiểm tra bằng test; không dùng thêm cache hay đồng bộ chỉ trong bộ nhớ |
| 2 | Cách xử lý thanh toán lỗi và rollback | Gọi cổng trước khi ghi booking/ghế, để exception làm rollback transaction | Giữ, đã viết test xác minh booking và ghế không đổi |
| 3 | Cách tạo API khách hàng với validation chi tiết | Dùng Bean Validation và ExceptionHandler tập trung | Giữ phần handler, thêm validation thủ công cho fullName sau trim để đúng quy tắc 2–80 ký tự |
