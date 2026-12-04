# TutorMatch

Ứng dụng tìm gia sư dành cho đồ án đại học. Học viên tìm gia sư theo môn và cấp học, gửi yêu cầu học thử và theo dõi phản hồi. Gia sư nộp hồ sơ để quản trị viên xét duyệt trước khi xuất hiện trong kết quả tìm kiếm.

## Chạy thử trong lớp

Cài JDK 17 và chạy lệnh sau trong thư mục chứa `pom.xml`. Lần đầu cần kết nối mạng để Maven Wrapper tải Maven và các thư viện.

Windows PowerShell

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Linux hoặc macOS

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Mở http://localhost:8080. Chế độ `demo` dùng H2 trong bộ nhớ. Mỗi lần khởi động, ứng dụng tạo lại tài khoản mẫu. Các yêu cầu học và thay đổi hồ sơ chỉ tồn tại trong phiên đó. Tệp CV tải lên nằm trong thư mục tạm của máy, bên dưới `tutormatch-demo-uploads`.

## Chạy với MySQL

Cài JDK 17 và MySQL 8. Nếu dùng Docker Compose, bạn có thể khởi động MySQL ngay trong thư mục chứa `pom.xml`:

```sh
docker compose up -d --wait
```

Chờ MySQL sẵn sàng. Ứng dụng mặc định kết nối tới cổng 3306 trên localhost bằng tài khoản `root`, mật khẩu trống. Nếu dùng mật khẩu riêng, đặt biến môi trường `DB_PASSWORD` trước khi khởi tạo MySQL và chạy ứng dụng. Với MySQL cài sẵn, tài khoản cần quyền tạo cơ sở dữ liệu `tutormatch` và các bảng trong đó.

Trên Windows PowerShell

```powershell
.\mvnw.cmd spring-boot:run
```

Trên Linux hoặc macOS

```sh
./mvnw spring-boot:run
```

Nếu đã cài Maven, bạn cũng có thể chạy `mvn spring-boot:run`.

Mở http://localhost:8080. Tệp PDF được lưu trong thư mục `uploads/` của thư mục chạy ứng dụng. Chạy `.\mvnw.cmd verify` trên Windows hoặc `./mvnw verify` trên Linux và macOS để kiểm tra các quy tắc nghiệp vụ và truy vấn tìm kiếm bằng H2.

## Tài khoản mẫu

Hệ thống tạo dữ liệu mẫu khi chưa có tài khoản. Tất cả dùng mật khẩu `password123`.

| Email | Vai trò | Trạng thái hồ sơ |
| --- | --- | --- |
| admin@tutormatch.vn | Quản trị viên | |
| tutor1@tutormatch.vn | Gia sư | Đã duyệt |
| tutor2@tutormatch.vn | Gia sư | Đã duyệt |
| tutor3@tutormatch.vn | Gia sư | Đã duyệt |
| tutor4@tutormatch.vn | Gia sư | Đã duyệt |
| tutor5@tutormatch.vn | Gia sư | Chờ duyệt |
| student1@tutormatch.vn | Học viên | |
| student2@tutormatch.vn | Học viên | |

## Thử một lượt đặt lịch

Trong chế độ demo, chọn vai trò ở trang đăng nhập để điền tài khoản mẫu. Bạn cũng có thể tìm gia sư ngay từ trang chủ trước khi đăng nhập. Chọn **Toán học** và **THPT** để tìm Nguyễn Minh Anh. Trên hồ sơ, đăng nhập bằng tài khoản học viên nếu cần. Kiểm tra môn và cấp học, nhập lịch mong muốn rồi gửi yêu cầu. Đăng nhập bằng `tutor1@tutormatch.vn` để phản hồi. Khi gia sư chấp nhận, hai bên xem được email của nhau trong danh sách yêu cầu.

## So sánh gia sư trước khi đặt lịch

Đăng nhập bằng tài khoản học viên và mở hồ sơ của hai gia sư từ trang tìm kiếm. Nhấn **Lưu gia sư** trên hồ sơ hoặc ngay trong kết quả để giữ bộ lọc đang dùng. Mục **Gia sư đã lưu** hiển thị môn, cấp học, kinh nghiệm, học vấn, học phí và hình thức dạy để so sánh. Nhập số giờ dự kiến mỗi tuần rồi nhấn **Ước tính học phí** để so sánh chi phí trong 4 tuần. Ví dụ, 2 giờ/tuần với mức 220.000 đ/giờ tương ứng 1.760.000 đ. Nhấn tên để mở lại hồ sơ và gửi yêu cầu học, hoặc **Bỏ lưu** để xóa khỏi danh sách cá nhân.

## Mười tính năng mới và kịch bản demo

Dữ liệu mẫu đã có giờ dạy hằng tuần, một buổi học thử của `student1` với `tutor1` diễn ra hôm qua, và vài đánh giá cũ. Mở ba cửa sổ trình duyệt riêng (hoặc cửa sổ ẩn danh) cho học viên, gia sư và quản trị viên để chuyển vai trò nhanh.

| # | Tính năng | Vai trò | Cách demo |
| --- | --- | --- | --- |
| 1 | **Giờ dạy hằng tuần** | Gia sư, học viên | `tutor1` mở **Bảng gia sư**, thêm Chủ nhật 14–16 giờ. Mở hồ sơ công khai để thấy khung giờ mới. Hệ thống từ chối khung giờ trùng hoặc giờ kết thúc trước giờ bắt đầu. |
| 2 | **Lịch sử xét duyệt hồ sơ** | Quản trị viên, gia sư | Quản trị viên từ chối `tutor5` kèm lý do. `tutor5` sửa và gửi lại hồ sơ; lý do cũ vẫn nằm trong **Lịch sử xét duyệt**. Trang xét duyệt của quản trị viên cho biết ai đã quyết định. |
| 3 | **Gợi ý khi không có kết quả** | Học viên, khách | Tìm **Toán học**, **THPT**, học phí tối đa 180.000. Trang đề xuất **Bỏ mức học phí tối đa · 1 gia sư** và **Xem mọi cấp học**. Chỉ hiện gợi ý thật sự có kết quả. |
| 4 | **Hẹn giờ học thử chính xác** | Học viên, gia sư | Trên hồ sơ Nguyễn Minh Anh, chọn thứ Bảy tới lúc 8:00. Giờ ngoài lịch dạy bị từ chối. Gia sư không thể nhận hai buổi học thử trùng giờ. |
| 5 | **Thêm vào lịch (.ics)** | Học viên, gia sư | Sau khi gia sư chấp nhận, nhấn **Thêm vào lịch (.ics)** và mở tệp bằng Google Calendar hoặc Outlook. Chỉ hai người tham gia tải được. |
| 6 | **Xác nhận đã học** | Học viên, gia sư | `student1` mở **Yêu cầu của tôi**, nhấn **Xác nhận đã học** cho buổi hôm qua. Gia sư thấy dấu xác nhận trên bảng gia sư. |
| 7 | **Đánh giá đã xác thực** | Học viên, khách | Sau khi xác nhận, chọn số sao và viết nhận xét. Điểm trung bình hiện trên hồ sơ, thẻ kết quả tìm kiếm và bảng gia sư. Mỗi buổi học chỉ đánh giá được một lần. |
| 8 | **Tóm tắt sau buổi học** | Gia sư, học viên | `tutor1` ghi nội dung đã học và bài tập về nhà cho buổi hôm qua. `student1` thấy tóm tắt trong yêu cầu của mình; hồ sơ công khai không hiển thị. |
| 9 | **Tạm ngừng nhận học viên** | Gia sư, học viên | `tutor1` nhấn **Tạm ngừng nhận học viên**. Hồ sơ vẫn công khai nhưng ẩn biểu mẫu gửi yêu cầu, và thẻ tìm kiếm có nhãn tạm ngừng. Nhấn **Mở lại** để nhận lại. |
| 10 | **Báo cáo gia sư và xuất CSV** | Quản trị viên | Mục **Báo cáo** liệt kê số yêu cầu, tỷ lệ chấp nhận, buổi học đã xác nhận và điểm đánh giá của từng gia sư. **Tải CSV** mở được trong Excel với tiếng Việt có dấu. |

Giờ học dùng múi giờ Việt Nam (`Asia/Ho_Chi_Minh`) bất kể múi giờ của máy chủ. Mã kiểm thử cho từng tính năng nằm trong `src/test/java/com/example/tutormatch/feature/`.

## Cách tìm gia sư

Truy vấn JPQL chỉ lấy hồ sơ đã duyệt thuộc tài khoản đang hoạt động. Môn và cấp học phải thuộc cùng một cặp mà gia sư đã đăng ký. Hai giới hạn học phí đều tính cả giá trị biên. Gia sư dạy cả hai hình thức đáp ứng được cả tìm kiếm trực tuyến và trực tiếp. Thành phố chỉ áp dụng cho hình thức trực tiếp và được so sánh không phân biệt chữ hoa, chữ thường. Kết quả xếp theo học phí tăng dần.

## Sơ đồ dữ liệu

```text
User (gia sư)    1 ----- 0..1 TutorProfile
TutorProfile     1 ----- N    TutorSubject
Subject          1 ----- N    TutorSubject
User (học viên)  1 ----- N    BookingRequest
TutorProfile     1 ----- N    BookingRequest
Subject          1 ----- N    BookingRequest
TutorProfile     1 ----- N    TutorAvailability
TutorProfile     1 ----- N    ProfileReview
User (quản trị)  1 ----- N    ProfileReview
```

Mỗi TutorSubject ghi một cấp học. Bộ ba hồ sơ, môn và cấp học là duy nhất. BookingRequest lưu cấp học đã chọn, lịch mong muốn, lời nhắn và trạng thái. Yêu cầu có thể kèm giờ học thử, thời điểm học viên xác nhận đã học, điểm đánh giá và tóm tắt của gia sư. TutorAvailability ghi các khung giờ dạy hằng tuần. ProfileReview giữ từng quyết định duyệt hoặc từ chối hồ sơ.
