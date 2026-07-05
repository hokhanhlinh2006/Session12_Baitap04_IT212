# TÀI LIỆU KỊCH BẢN KIỂM THỬ (TEST CASE SPECIFICATION)

Tài liệu này mô tả danh sách các kịch bản kiểm thử (Test Cases) dành cho tính năng **Đăng ký tài khoản trực tuyến (eKYC)** thuộc hệ thống Ngân hàng điện tử.

---

## 1. Phân tích Các Quy Tắc Nghiệp Vụ & Ràng Buộc Dữ Liệu
Dựa vào mã nguồn của DTO (`RegisterRequest`), Thực thể (`Account`) và các tầng Nghiệp vụ, dưới đây là các ràng buộc bắt buộc của đầu vào:
*   **fullName (Họ và tên):** Không được để trống (Annotation `@NotBlank`). Không chứa các ký tự đặc biệt hoặc chữ số (quy chuẩn chung).
*   **email (Địa chỉ Email):** Không được để trống (`@NotBlank`), phải đúng định dạng email chuẩn RFC 5322 (`@Email`). Phải là duy nhất trong hệ thống (duy nhất CSDL) và có độ dài tối đa 50 ký tự trong DB.
*   **phone (Số điện thoại):** Không được để trống (`@NotBlank`). Cần đúng chuẩn số điện thoại Việt Nam (10 chữ số, bắt đầu bằng các đầu số 03, 05, 07, 08, 09). Phải là duy nhất trong hệ thống và có độ dài tối đa 15 ký tự trong DB.
*   **citizenId (Số CCCD):** Không được để trống (`@NotBlank`), bắt buộc chứa chính xác **12 chữ số** (Annotation `@Pattern(regexp = "^\\d{12}$")`). Phải là duy nhất trong hệ thống.
*   **accountNumber (Số tài khoản):** Được sinh tự động 10 chữ số riêng biệt không trùng lặp khi đăng ký thành công. Trạng thái mặc định là `"PENDING"`.

---

## 2. Bảng Danh Sách Kịch Bản Kiểm Thử (Test Case Suite)

| STT | Mã Test Case | Tên Trường | Loại Kiểm Thử | Mô Tả Kịch Bản | Dữ Liệu Đầu Vào (Input) | Kết Quả Mong Đợi |
|---|---|---|---|---|---|---|
| **I** | **POSITIVE TEST CASES** | | | | | |
| 1 | `TC-REG-POS-01` | Tất cả | Positive | Đăng ký tài khoản thành công với tất cả dữ liệu hợp lệ | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam.nguyen@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Hệ thống trả về mã **201 Created**, tạo mới tài khoản với `status` = "PENDING" và sinh ngẫu nhiên `accountNumber` gồm 10 chữ số. |
| **II** | **NEGATIVE TEST CASES (Trường hợp lỗi)** | | | | | |
| 2 | `TC-REG-NEG-01` | `fullName` | Negative | Họ tên bỏ trống hoặc chỉ chứa khoảng trắng | `fullName`: "   "<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Trả về mã lỗi validation **400 Bad Request**: "Họ và tên không được để trống" |
| 3 | `TC-REG-NEG-02` | `fullName` | Negative | Họ tên chứa ký tự số hoặc ký tự đặc biệt | `fullName`: "Nguyễn Văn 123"<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Hệ thống trả về lỗi định dạng tên không hợp lệ. |
| 4 | `TC-REG-NEG-03` | `email` | Negative | Email để trống hoặc chứa khoảng trắng | `fullName`: "Nguyễn Văn Nam"<br>`email`: ""<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Trả về mã lỗi validation **400 Bad Request**: "Email không được để trống" |
| 5 | `TC-REG-NEG-04` | `email` | Negative | Email sai định dạng (thiếu ký tự `@`) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam.gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Trả về mã lỗi validation **400 Bad Request**: "Email không đúng định dạng" |
| 6 | `TC-REG-NEG-05` | `email` | Negative | Email sai định dạng (thiếu tên miền miền sau `@`) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail"<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Trả về mã lỗi validation **400 Bad Request**: "Email không đúng định dạng" |
| 7 | `TC-REG-NEG-06` | `email` | Negative | Trùng lặp Email đã tồn tại trong CSDL | `fullName`: "Nguyễn Hoàng Anh"<br>`email`: "nam.nguyen@gmail.com"<br>`phone`: "0922334455"<br>`citizenId`: "001099123456" | Trả về mã lỗi nghiệp vụ **400 Bad Request**: "Email này đã được sử dụng!" |
| 8 | `TC-REG-NEG-07` | `phone` | Negative | Số điện thoại để trống | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: ""<br>`citizenId`: "001099015678" | Trả về mã lỗi validation **400 Bad Request**: "Số điện thoại không được để trống" |
| 9 | `TC-REG-NEG-08` | `phone` | Negative | Số điện thoại chứa ký tự đặc biệt hoặc chữ chữ cái | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "091234abcd"<br>`citizenId`: "001099015678" | Trả về mã lỗi validation **400 Bad Request** hoặc lỗi định dạng số điện thoại. |
| 10 | `TC-REG-NEG-09` | `phone` | Negative | Số điện thoại có định dạng đầu số không đúng chuẩn VN | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "0234567890"<br>`citizenId`: "001099015678" | Trả về thông báo lỗi số điện thoại Việt Nam không hợp lệ. |
| 11 | `TC-REG-NEG-10` | `phone` | Negative | Trùng lặp Số điện thoại đã tồn tại trong hệ thống | `fullName`: "Lê Văn Thắng"<br>`email`: "thang@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "002099015678" | Trả về mã lỗi nghiệp vụ **400 Bad Request**: "Số điện thoại này đã được đăng ký trong hệ thống!" |
| 12 | `TC-REG-NEG-11` | `citizenId` | Negative | Số CCCD để trống | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: ""<br> | Trả về mã lỗi validation **400 Bad Request**: "Số CCCD không được để trống" |
| 13 | `TC-REG-NEG-12` | `citizenId` | Negative | Số CCCD chứa chữ cái hoặc ký tự đặc biệt | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "001099a123bc" | Trả về mã lỗi validation **400 Bad Request**: "Số CCCD phải chứa đúng 12 chữ số" |
| 14 | `TC-REG-NEG-13` | `citizenId` | Negative | Trùng lặp Số CCCD đã được đăng ký tài khoản | `fullName`: "Hoàng Văn Hùng"<br>`email`: "hung.hw@gmail.com"<br>`phone`: "0867891234"<br>`citizenId`: "001099015678" | Trả về mã lỗi nghiệp vụ **400 Bad Request**: "Khách hàng đã mở tài khoản bằng số căn cước công dân này!" |
| **III** | **BOUNDARY TEST CASES (Trường hợp biên)** | | | | | |
| 15 | `TC-REG-BND-01` | `fullName` | Boundary | Độ dài tên quá ngắn (1 ký tự duy nhất) | `fullName`: "A"<br>`email`: "a.nguyen@gmail.com"<br>`phone`: "0987654321"<br>`citizenId`: "001201045612" | Biên dưới hợp lệ (hoặc trả lỗi nếu hệ thống cấu hình họ tên từ 2 ký tự trở lên). |
| 16 | `TC-REG-BND-02` | `fullName` | Boundary | Độ dài họ tên quá dài (Vượt quá 255 ký tự) | `fullName`: Chuỗi 256 ký tự "A..."<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Hệ thống trả lỗi validation hoặc cắt bớt, ngăn chặn tràn bộ nhớ trong Database. |
| 17 | `TC-REG-BND-03` | `email` | Boundary | Độ dài Email đạt mức tối đa CSDL (đúng 50 ký tự) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "abcdefghijklmnopqrstuvwxyz1234567890@gmail.com" (50 ký tự)<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Đăng ký thành công (Mã 201). Hệ thống lưu trữ bình thường không bị cắt chuỗi. |
| 18 | `TC-REG-BND-04` | `email` | Boundary | Độ dài Email vượt quá giới hạn CSDL (51 ký tự) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "abcdefghijklmnopqrstuvwxyz12345678901@gmail.com" (51 ký tự)<br>`phone`: "0912345678"<br>`citizenId`: "001099015678" | Trả lỗi ngăn chặn hoặc thông báo email vượt quá 50 ký tự trước khi lưu vào DB. |
| 19 | `TC-REG-BND-05` | `phone` | Boundary | Số điện thoại Việt Nam thiếu số (9 chữ số) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "091234567"<br>`citizenId`: "001099015678" | Trả lỗi validation không đúng định dạng/độ dài số điện thoại VN. |
| 20 | `TC-REG-BND-06` | `phone` | Boundary | Số điện thoại Việt Nam thừa số (11 chữ số) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "09123456789"<br>`citizenId`: "001099015678" | Trả lỗi validation không đúng định dạng/độ dài số điện thoại VN. |
| 21 | `TC-REG-BND-07` | `citizenId` | Boundary | Số CCCD thiếu số (chỉ có 11 chữ số) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "00109901567" | Trả về mã lỗi validation **400 Bad Request**: "Số CCCD phải chứa đúng 12 chữ số" |
| 22 | `TC-REG-BND-08` | `citizenId` | Boundary | Số CCCD thừa số (chứa 13 chữ số) | `fullName`: "Nguyễn Văn Nam"<br>`email`: "nam@gmail.com"<br>`phone`: "0912345678"<br>`citizenId`: "0010990156789" | Trả về mã lỗi validation **400 Bad Request**: "Số CCCD phải chứa đúng 12 chữ số" |
