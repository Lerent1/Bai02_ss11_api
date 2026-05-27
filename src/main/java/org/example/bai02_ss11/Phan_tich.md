# Phần 1 - Phân tích Logic

## 1. Tổng quan nghiệp vụ

Theo yêu cầu hệ thống quản lý kho:

- Không cho phép tồn kho âm.
- Sản phẩm phải tồn tại trước khi cập nhật.
- Mọi thay đổi tồn kho phải được lưu vào cơ sở dữ liệu.

Phương thức `updateStock()` hiện tại đã kiểm tra sự tồn tại của sản phẩm và tính toán tồn kho mới, tuy nhiên vẫn còn một số lỗi logic khiến dữ liệu tồn kho không chính xác.

---

## 2. Lỗi logic thứ nhất: Sai loại Exception cho lỗi nghiệp vụ

### Phân tích

Khi người dùng yêu cầu trừ số lượng lớn hơn tồn kho hiện có:

Ví dụ:

```text
Tồn kho hiện tại: 10
Yêu cầu xuất kho: -15

Tồn kho mới = -5
```

Đây là lỗi do dữ liệu đầu vào không hợp lệ theo quy tắc nghiệp vụ.

Tuy nhiên hệ thống lại ném:

```java
//IllegalStateException
```

Trong khi đây không phải lỗi trạng thái hệ thống mà là lỗi vi phạm quy tắc nghiệp vụ.

### Cách xử lý đúng

Nên sử dụng:

```java
//IllegalArgumentException
```

để biểu thị rằng yêu cầu cập nhật tồn kho không hợp lệ.

---

## 3. Lỗi logic thứ hai: Không lưu thay đổi vào cơ sở dữ liệu

### Phân tích

Sau khi cập nhật tồn kho trong đối tượng Product, hệ thống trả kết quả ngay mà không gọi:

```java
//productRepository.save(product);
```

Điều này dẫn đến:

- Giá trị tồn kho chỉ thay đổi trong bộ nhớ tạm thời.
- Cơ sở dữ liệu không được cập nhật.
- Các lần truy vấn sau vẫn nhận dữ liệu cũ.

Ví dụ:

```text
Tồn kho hiện tại: 100

Nhập thêm: 50

Tồn kho mới trong object: 150
```

Nhưng vì không gọi save:

```text
Database vẫn lưu: 100
```

=> Dữ liệu tồn kho bị sai lệch.

---

## 4. Kiểm tra các logic còn lại

### Kiểm tra sản phẩm tồn tại

```java
//Optional<Product> productOpt = productRepository.findById(productId);
//
//if (productOpt.isEmpty()) {
//    throw new IllegalArgumentException(
//        "Product not found with ID: " + productId
//    );
//}
```

Logic này đúng vì hệ thống không cho phép cập nhật tồn kho của sản phẩm không tồn tại.

---

### Tính toán tồn kho mới

```java
int newStock = currentStock + quantityChange;
```

Logic này đúng vì:

- quantityChange > 0: nhập thêm hàng.
- quantityChange < 0: xuất hàng.
- quantityChange = 0: không thay đổi tồn kho.

---

## 5. Kết luận

Phương thức `updateStock()` hiện có 2 lỗi logic chính:

### Lỗi 1

Sử dụng sai loại Exception:

```java
//IllegalStateException
```

Nên đổi thành:

```java
//IllegalArgumentException
```

để phản ánh đúng lỗi nghiệp vụ khi tồn kho sau cập nhật nhỏ hơn 0.

### Lỗi 2

Không gọi:

```java
//productRepository.save(product);
```

sau khi cập nhật tồn kho.

Điều này khiến thay đổi không được ghi nhận vào cơ sở dữ liệu và dẫn đến dữ liệu tồn kho không chính xác.