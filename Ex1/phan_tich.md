# Phân tích bài toán đo hiệu năng

Việc chèn thủ công logic đo thời gian bằng `System.currentTimeMillis()` vào từng phương thức vi phạm nguyên tắc:

## 1. Single Responsibility Principle (SRP)

Mỗi class chỉ nên có một trách nhiệm duy nhất.

Trong ví dụ:
- `TransactionService` có trách nhiệm xử lý nghiệp vụ giao dịch.
- Nhưng lại kiêm luôn việc đo hiệu năng và ghi log.

Điều này làm class bị pha trộn nhiều trách nhiệm khác nhau.

---

## 2. Separation of Concerns (SoC)

Logging hiệu năng là một cross-cutting concern (mối quan tâm cắt ngang).

Việc nhúng trực tiếp code log vào business logic gây:
- Code Tangling (logic bị rối)
- Code Duplication (lặp mã)
- Khó bảo trì
- Dễ quên log ở các method mới

---

## 3. Giải pháp phù hợp

Sử dụng Spring AOP với `@Around Advice` để:
- Tách biệt hoàn toàn logic đo hiệu năng khỏi business logic
- Tự động áp dụng cho toàn bộ package service
- Dễ mở rộng và bảo trì

**5. Kết quả chạy**
```java
    transactionService.processPayment("123456", 5000);
```

```log
SERVICE: Đang xử lý thanh toán cho tài khoản 123456
LOG: TransactionService.processPayment(..) chạy trong 151ms
```



