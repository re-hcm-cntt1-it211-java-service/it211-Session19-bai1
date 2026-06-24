# BT1 - Token hết hạn sớm: Vấn đề Access Token

## 1. Phân tích nguyên nhân

Trong đoạn mã ban đầu:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);
```

Lỗi nằm ở chỗ thời gian sống của Access Token được chuyển đổi từ **30 giây** sang mili giây, thay vì **15 phút** theo yêu cầu nghiệp vụ.

Hệ quả:

- Token vừa tạo ra chỉ dùng được khoảng 30 giây.
- Sau mốc này, `validateToken()` sẽ thất bại vì JWT đã quá hạn.
- Người dùng đang xem giỏ hàng hoặc theo dõi đơn hàng sẽ bị yêu cầu đăng nhập lại liên tục.

Nguyên nhân gốc rễ không nằm ở thư viện JWT, mà nằm ở cấu hình TTL sai đơn vị thời gian.

## 2. Cách sửa

Tôi đã đổi thời gian sống sang 15 phút bằng `TimeUnit.MINUTES.toMillis(15)`:

```java
static final Duration ACCESS_TOKEN_TTL = Duration.ofMillis(TimeUnit.MINUTES.toMillis(15));
```

Điểm chính:

- Đúng yêu cầu bài toán.
- Cách viết rõ đơn vị thời gian.
- Tránh nhầm lẫn giữa giây, phút và mili giây.

## 3. Chứng minh token hết hạn sau 15 phút

Project có test `TokenServiceTest`:

- Kiểm tra chênh lệch giữa `issuedAt` và `expiration` đúng bằng 15 phút.
- Kiểm tra token còn hợp lệ ở mốc `14 phút 59 giây`.
- Kiểm tra token không còn hợp lệ ở mốc `15 phút 01 giây`.

Ngoài ra, khi chạy ứng dụng, `TokenDemoRunner` sẽ in log tiếng Việt:

- thời điểm phát hành
- thời điểm hết hạn
- thời gian sống của token

## 4. Cách chạy

```bash
gradlew test
gradlew bootRun
```

## 5. Kết luận

Người dùng bị buộc đăng nhập lại sau 30 giây vì cấu hình TTL sai:

- đề bài yêu cầu: **15 phút**
- mã cũ đặt thành: **30 giây**

Mã nguồn hiện tại đã sửa đúng yêu cầu nghiệp vụ và có test chứng minh rõ ràng.
