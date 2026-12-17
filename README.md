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

Vào chế độ `demo`, đăng nhập bằng **Tìm gia sư 1** rồi mở **Lịch và lớp học** ở thanh điều hướng. Học viên này có hai lớp mẫu. Chọn lớp Toán THPT với Nguyễn Minh Anh. Dùng một cửa sổ riêng tư để đăng nhập **Gia sư đã duyệt** và giữ cả hai vai trò trên màn hình. Hai tài khoản đều dùng mật khẩu `password123`.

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
- Huy hiệu và tin nhắn trong lớp cập nhật khi mở ứng dụng. Hệ thống chỉ gửi email cho luồng đặt lại mật khẩu khi đã cấu hình SMTP.
- Hibernate cập nhật bảng với `ddl-auto=update`. Đường nâng cấp từ dữ liệu lớp cũ đã được thử trên MySQL 8.4. Khi cần đổi tên cột hoặc siết ràng buộc dữ liệu, dự án sẽ cần các migration có phiên bản.

## Chạy với MySQL

Cài JDK 17 và MySQL 8. Nếu dùng Docker Compose, bạn có thể khởi động MySQL và Mailpit ngay trong thư mục chứa `pom.xml`:

```sh
docker compose up -d --wait
```

Chờ MySQL sẵn sàng. Ứng dụng mặc định kết nối tới cổng 3306 trên localhost bằng tài khoản `root`, mật khẩu trống. Nếu dùng mật khẩu riêng, đặt biến môi trường `DB_PASSWORD` trước khi khởi tạo MySQL và chạy ứng dụng. Với MySQL cài sẵn, tài khoản cần quyền tạo cơ sở dữ liệu `tutormatch` và các bảng trong đó. Mailpit đi kèm mở cổng SMTP `1025` và hộp thư web tại http://localhost:8025.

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

## Email đặt lại mật khẩu

### Gmail API trên Railway Hobby

Bật Gmail API trong Google Cloud. Tạo OAuth client loại Desktop app và cấp quyền `https://www.googleapis.com/auth/gmail.send` với `access_type=offline` cho tài khoản gửi thư. Lưu các biến sau trong Railway Variables, không đưa thông tin xác thực vào Git.

| Biến | Giá trị |
| --- | --- |
| `GMAIL_CLIENT_ID` | ID của OAuth client |
| `GMAIL_CLIENT_SECRET` | Khóa bí mật của OAuth client |
| `GMAIL_REFRESH_TOKEN` | Refresh token của tài khoản gửi thư |
| `MAIL_FROM` | Địa chỉ Gmail đã cấp quyền |

Khi có `GMAIL_REFRESH_TOKEN`, ứng dụng gửi qua Gmail API bằng HTTPS. Nếu Google từ chối cấp lại quyền, ứng dụng không tự chuyển sang SMTP. Để dùng SMTP cục bộ, bỏ biến `GMAIL_REFRESH_TOKEN`.

### SMTP cục bộ

Chạy `docker compose up -d mailpit` rồi khởi động ứng dụng như bình thường. Cấu hình mặc định gửi thư vào Mailpit trên máy cục bộ. Đặt `MAIL_HOST` thành chuỗi rỗng để tắt gửi thư.

Mở http://localhost:8025 để xem email tiếng Việt kèm liên kết `<APP_BASE_URL>/reset-password?token=...`. Ứng dụng luôn tạo liên kết từ `APP_BASE_URL` thay vì đọc tiêu đề `Host` từ yêu cầu HTTP.

| Biến | Mặc định cục bộ | Mặc định `railway` | Ý nghĩa |
| --- | --- | --- | --- |
| `APP_BASE_URL` | `http://localhost:8080` | `https://${RAILWAY_PUBLIC_DOMAIN}` | Địa chỉ gốc tin cậy để tạo liên kết `/reset-password?token=...` |
| `MAIL_HOST` | `127.0.0.1` | Trống | Máy chủ SMTP; bỏ trống nếu không gửi email |
| `MAIL_PORT` | `1025` | `587` | Cổng SMTP (`1025` với Mailpit) |
| `MAIL_USERNAME` | Trống | Trống | Tài khoản đăng nhập SMTP |
| `MAIL_PASSWORD` | Trống | Trống | Mật khẩu hoặc khóa API SMTP |
| `MAIL_FROM` | `no-reply@tutormatch.vn` | `no-reply@tutormatch.vn` | Địa chỉ người gửi hiển thị trên email |
| `MAIL_SMTP_AUTH` | `false` | `true` | Bật xác thực SMTP |
| `MAIL_SMTP_STARTTLS` | `false` | `true` | Bật STARTTLS khi kết nối SMTP |

## Bản trình diễn trên Railway

Ứng dụng hỗ trợ THCS và THPT tại Hà Nội. Bạn có thể chọn quận/huyện ngay trên trang chủ hoặc lọc kết quả theo khu vực.

Để chạy bản trình diễn trên Railway, đặt `SPRING_PROFILES_ACTIVE=demo`, `SERVER_ADDRESS=0.0.0.0`, `SERVER_FORWARD_HEADERS_STRATEGY=native` và `SERVER_SERVLET_SESSION_COOKIE_SECURE=true`. Bản này dùng H2 trong bộ nhớ và tạo lại dữ liệu mẫu mỗi lần khởi động. Mọi người có thể đăng nhập nhanh với quyền quản trị trên dữ liệu mẫu.

## Triển khai trên Railway với MySQL

Railway xây dựng ứng dụng từ `Dockerfile` và chạy với profile `railway`. Tạo một dịch vụ MySQL và một dịch vụ ứng dụng trong cùng môi trường. Nếu dịch vụ cơ sở dữ liệu có tên `MySQL`, đặt các biến sau cho ứng dụng.

| Biến | Giá trị |
| --- | --- |
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}` |
| `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `ADMIN_PASSWORD` | Mật khẩu riêng cho quản trị viên, ít nhất 16 ký tự và tối đa 72 byte UTF-8 |
| `APP_BASE_URL` | Địa chỉ gốc công khai của ứng dụng (ví dụ `https://tutormatch.up.railway.app`) nếu bật gửi email |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | Thông số SMTP khi bật tính năng gửi email đặt lại mật khẩu |

Gắn volume vào `/data` trên dịch vụ ứng dụng để giữ tệp CV khi triển khai lại. Đặt *Healthcheck Path* thành `/ready` và tạo tên miền công khai cho ứng dụng. Từ thư mục dự án, dùng `railway link` để liên kết dịch vụ, sau đó chạy `railway up --service TutorMatch`.

Lần khởi động đầu tiên tạo danh mục môn học và tài khoản quản trị `admin@tutormatch.vn`. Có thể đặt `ADMIN_EMAIL` trước khi triển khai để dùng email khác. `ADMIN_PASSWORD` chỉ dùng khi tạo tài khoản. Profile `railway` tắt dữ liệu mẫu.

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
| tutor6@tutormatch.vn đến tutor12@tutormatch.vn | Gia sư | Đã duyệt |
| student1@tutormatch.vn | Học viên | |
| student2@tutormatch.vn | Học viên | |
| student3@tutormatch.vn đến student6@tutormatch.vn | Học viên | |

Đăng nhập bằng `tutor8@tutormatch.vn` để phản hồi yêu cầu học Ngữ văn của `student3`. Hồ sơ `tutor6` có hai đánh giá môn Sinh học với điểm trung bình 4,5 sao.

## Thêm CV vào hồ sơ gia sư

Trong **Bảng gia sư**, chọn **Thêm CV** hoặc **Cập nhật CV**, chọn tệp PDF tối đa 5 MB rồi nhấn **Gửi hồ sơ để duyệt**. Để trống ô chọn tệp nếu muốn giữ CV cũ. Gia sư có thể tải lại CV trong trang chỉnh sửa ngay cả khi hồ sơ đang chờ duyệt. Sau khi hồ sơ được duyệt, mọi người đều có thể tải CV từ hồ sơ công khai.

## Thử một lượt đặt lịch

Trong chế độ demo, chọn vai trò ở trang đăng nhập để đăng nhập ngay bằng tài khoản mẫu. Bạn cũng có thể tìm gia sư ngay từ trang chủ trước khi đăng nhập. Chọn **Toán học** và **THPT** để tìm Nguyễn Minh Anh. Trên hồ sơ, đăng nhập bằng tài khoản **Tìm gia sư** nếu cần. Kiểm tra môn và cấp học, nhập lịch mong muốn rồi gửi yêu cầu. Đăng nhập bằng `tutor1@tutormatch.vn` để phản hồi. Khi gia sư chấp nhận, hai bên xem được email của nhau trong danh sách yêu cầu.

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
