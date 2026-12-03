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

| Thời gian | Thao tác và kết quả |
| --- | --- |
| 0:00–0:30 | **Học viên** mở **Lịch và lớp học**. Chỉ vào hai màu lớp và hạn bài tập. Nhấn **Toán học · 2 thẻ đến hạn**, mở đáp án, chọn **Đã nhớ**. Thẻ đầu chuyển sang ngày ôn sau 2 ngày. |
| 0:30–1:15 | **Gia sư** vào lớp Toán → **Buổi học**. Nhập “Luyện vẽ parabol”, **19:00 ngày kia**, **60 phút**. Lịch tiếng Anh của học viên trùng giờ. Giữ chủ đề và thời lượng, đổi thành **20:00 ngày kia**, gửi lại. Nhấn **Tải lịch (.ics)** cho buổi mới. Mở tệp trong lịch trên máy trình diễn và đối chiếu 20:00–21:00 giờ Việt Nam, tên môn và hai người tham gia. |
| 1:15–1:50 | **Học viên** mở **Mục tiêu**, đánh dấu đạt “Tự vẽ parabol khi biết ba điểm”. Vào **Nhật ký**, nhập “Vẽ parabol”, giữ ngày hôm nay, ghi **30 phút**. Nhấn **Xem biểu đồ 7 ngày**. Tổng tăng từ **70 lên 100 phút**, mục tiêu đạt **2/2**. |
| 1:50–2:35 | **Học viên** mở **Bài tập**, nộp “Đỉnh (2, −1), trục đối xứng x = 2”. **Gia sư** mở **Bài chờ nhận xét** từ lịch chung, nhập “Đúng tọa độ đỉnh”. Bài rời hàng đợi và nhận xét xuất hiện trong lớp. |
| 2:35–3:15 | **Học viên** nhắn “Em nên luyện thêm bài nào?”. **Gia sư** chọn cửa sổ lớp, mở huy hiệu **Tin nhắn**, trả lời “Em thử y = x² − 6x + 5 nhé”. Khi hai cửa sổ đang hiển thị, cuộc trò chuyện cập nhật mỗi 3 giây; người gửi thấy **Đã xem**. |
| 3:15–4:10 | **Học viên** vào lớp tiếng Anh → **Buổi học** → **Xác nhận đã học** cho buổi phát âm hôm qua mà gia sư đã xác nhận. Cả hai xác nhận mới mở được đánh giá. Mỗi học viên có một phiếu cho mỗi gia sư, kể cả khi học nhiều lớp. Mở **Đánh giá**, chọn **5 sao**, nhập “Ví dụ phát âm dễ nhớ”, rồi đăng. Mở hồ sơ gia sư để xem nhận xét ẩn tên. |
| 4:10–5:00 | Từ **Tìm gia sư**, chọn **Đánh giá cao nhất**, nhấn tìm. Trần Quốc Bảo đứng đầu dù học phí của một số gia sư thấp hơn. Nhấn **Lưu gia sư** rồi mở **Gia sư đã lưu** để xem số sao khi so sánh. |

Chọn **Điểm và số lượt đánh giá** để cân nhắc cỡ mẫu, hoặc **Đánh giá cao nhất** để xếp theo điểm trung bình thuần. Khi nâng cấp dữ liệu cũ, buổi đã đánh dấu hoàn thành vẫn được tính; hệ thống giữ nguyên lịch sử, không tạo giờ xác nhận giả. Học viên quay lại có thể cập nhật cùng một nhận xét ở bất kỳ lớp đã chấp nhận nào với gia sư đó.

Với tài khoản mới, gửi và chấp nhận yêu cầu học để mở một lớp trống. Hai bên có thể vào phòng từ chính yêu cầu đã chấp nhận. Dữ liệu minh họa của hai lớp chỉ được tạo trong chế độ `demo`.

### Chạy lại kịch bản bằng trình duyệt

Kịch bản tự động thao tác trên hai phiên Chromium độc lập và đọc tệp lịch tải xuống bằng thư viện iCalendar. Khởi động một phiên demo mới trước mỗi lần chạy để khôi phục lịch, thẻ và bài tập mẫu. Cần Python 3 cùng các gói sau.

```sh
python -m pip install playwright icalendar
python -m playwright install chromium
python scripts/rehearse_demo.py http://localhost:8080
```

## Phạm vi của đồ án

- Lịch hiển thị theo giờ Việt Nam (UTC+7). Tệp xuất dùng UTC để ứng dụng lịch của người nhận có thể đổi sang giờ địa phương.
- Gia sư quản lý lịch. Khi đổi giờ, gia sư hủy buổi cũ và tạo buổi mới; học viên có thể đề nghị giờ khác qua tin nhắn trong lớp.
- Huy hiệu và tin nhắn cập nhật khi mở ứng dụng. Phiên bản này chưa gửi email hay thông báo đẩy.
- Hibernate cập nhật bảng với `ddl-auto=update`. Đường nâng cấp từ dữ liệu lớp cũ đã được thử trên MySQL 8.4. Khi cần đổi tên cột hoặc siết ràng buộc dữ liệu, dự án sẽ cần các migration có phiên bản.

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
