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

## Trình diễn lớp học trong 5 phút

Vào chế độ `demo`, đăng nhập bằng **Học viên 1** rồi mở **Lịch và lớp học** ở thanh điều hướng. Học viên này có hai lớp mẫu. Chọn lớp Toán THPT với Nguyễn Minh Anh. Dùng một cửa sổ riêng tư để đăng nhập **Gia sư đã duyệt** và giữ cả hai vai trò trên màn hình. Hai tài khoản đều dùng mật khẩu `password123`.

| Chức năng | Thao tác trình diễn | Kết quả quan sát được |
| --- | --- | --- |
| Lịch và việc cần làm | Mở **Lịch và lớp học** ở tài khoản học viên. | Lịch 7 ngày tô màu theo lớp và đánh dấu hạn nộp. Dùng mũi tên để đổi tuần. Chọn một buổi hoặc bài cần nộp để đến đúng lớp. |
| Xếp lịch buổi học | Gia sư vào **Buổi học**, nhập chủ đề, giờ và thời lượng. Thử thêm một buổi trùng giờ. | Buổi mới xuất hiện cho hai bên. Hệ thống báo trùng lịch của gia sư hoặc học viên. |
| Xuất lịch cá nhân | Nhấn **Tải lịch (.ics)** bên cạnh buổi vừa thêm. | Mở tệp trong ứng dụng lịch để xem đúng chủ đề và giờ học. Giao diện lớp dùng giờ Việt Nam. |
| Mục tiêu chung | Trong **Mục tiêu**, thêm một mục tiêu rồi nhấn **Đánh dấu đạt**. | Hai bên thấy trạng thái mới và có thể mở lại mục tiêu. |
| Giao, nộp và nhận xét bài | Học viên nộp bài đồ thị có sẵn. Gia sư mở **Bài chờ nhận xét** từ lịch lớp, ghi nhận xét. | Bài chuyển khỏi hàng đợi của từng người sau khi họ làm xong phần của mình. Học viên đọc được nhận xét. |
| Trao đổi trong lớp | Gửi một câu hỏi trong **Tin nhắn**. Giữ cửa sổ gia sư ở mục Tiến độ. Số tin chưa đọc xuất hiện khi cửa sổ được chọn hoặc trong 10 giây. Mở Tin nhắn và trả lời. | Cả hai thấy tên người gửi, nội dung và thời điểm gửi. |
| Nhật ký tự học | Học viên ghi 30 phút luyện vẽ đồ thị trong **Nhật ký**. | Buổi tự học xuất hiện theo ngày cùng nội dung đã luyện. |
| Biểu đồ tiến độ | Mở **Tiến độ** sau khi ghi nhật ký và đánh dấu mục tiêu. | Tổng tự học của lớp Toán tăng từ 70 lên 100 phút. Biểu đồ 7 ngày, chuỗi ngày tự học và thanh tiến độ mục tiêu cùng cập nhật. |
| Thẻ ôn cách quãng | Trong **Thẻ ôn tập**, đoán đáp án, mở thẻ rồi chọn **Đã nhớ**. | Thẻ đầu tiên chuyển sang lịch ôn sau 2 ngày. Chọn **Ôn lại ngày mai** với thẻ khó. |
| Đánh giá sau buổi học | Học viên vào **Đánh giá**, chọn số sao, viết nhận xét rồi mở hồ sơ công khai của gia sư. | Hồ sơ cập nhật điểm trung bình và nhận xét ẩn tên. Lớp Toán đã có buổi hoàn thành. Ở lớp tiếng Anh, học viên có thể tự xác nhận buổi luyện phát âm đã kết thúc để mở đánh giá ngay. Điểm sao cũng xuất hiện khi tìm kiếm và so sánh gia sư đã lưu. |

Với tài khoản mới, gửi và chấp nhận yêu cầu học để mở một lớp trống. Hai bên có thể vào phòng từ chính yêu cầu đã chấp nhận. Dữ liệu minh họa của hai lớp chỉ được tạo trong chế độ `demo`.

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
```

Mỗi TutorSubject ghi một cấp học. Bộ ba hồ sơ, môn và cấp học là duy nhất. BookingRequest lưu cấp học đã chọn, lịch mong muốn, lời nhắn và trạng thái.
