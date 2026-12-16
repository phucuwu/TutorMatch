package com.example.tutormatch.config;

import com.example.tutormatch.classroom.DemoClassrooms;
import org.springframework.beans.factory.ObjectProvider;
import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.entity.TutorAvailability;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorAvailabilityRepository;
import com.example.tutormatch.repository.TutorProfileRepository;
import com.example.tutormatch.repository.TutorSubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@org.springframework.core.annotation.Order(0)
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private static final List<String> SUBJECT_NAMES = List.of(
            "Math", "Physics", "Chemistry", "Biology", "English", "Literature", "History", "Computer Science");
    private static final List<DemoTutor> TUTORS = List.of(
            new DemoTutor("Nguyễn Minh Anh", "Cầu Giấy", TeachingMode.BOTH, 4, 220000,
                    "Math", "Physics", Level.SECONDARY, "Em sẽ học cách vẽ hình và đọc đồ thị trước khi giải bài toán."),
            new DemoTutor("Trần Quốc Bảo", "Ba Đình", TeachingMode.ONLINE, 3, 180000,
                    "English", "Literature", Level.SECONDARY, "Mỗi buổi học có phần luyện nói và sửa một đoạn văn ngắn."),
            new DemoTutor("Lê Thu Hà", "Đống Đa", TeachingMode.IN_PERSON, 5, 250000,
                    "Chemistry", "Biology", Level.SECONDARY, "Cùng giải thích các hiện tượng trong đời sống qua thí nghiệm đơn giản."),
            new DemoTutor("Phạm Đức Huy", "Long Biên", TeachingMode.ONLINE, 2, 160000,
                    "Computer Science", "Math", Level.SECONDARY, "Học lập trình Python qua trò chơi và các bài toán nhỏ."),
            new DemoTutor("Vũ Khánh Linh", "Hoàn Kiếm", TeachingMode.BOTH, 3, 200000,
                    "History", "Literature", Level.SECONDARY, "Học theo dòng thời gian và luyện viết đoạn văn có dẫn chứng."),
            new DemoTutor("Bùi Hải Yến", "Hai Bà Trưng", TeachingMode.BOTH, 6, 240000,
                    "Biology", "Chemistry", Level.SECONDARY, "Luyện bài tập di truyền bằng sơ đồ và bảng xác suất."),
            new DemoTutor("Đặng Nhật Nam", "Thanh Xuân", TeachingMode.IN_PERSON, 7, 280000,
                    "Physics", "Math", Level.SECONDARY, "Dùng đồ thị chuyển động để giải các bài cơ học và giải tích."),
            new DemoTutor("Hoàng Mai Chi", "Hà Đông", TeachingMode.ONLINE, 4, 190000,
                    "Literature", "English", Level.SECONDARY, "Luyện đọc hiểu qua truyện ngắn, sau đó kể lại bằng lời của mình."),
            new DemoTutor("Ngô Tuấn Kiệt", "Hoàng Mai", TeachingMode.BOTH, 8, 320000,
                    "Computer Science", "Computer Science", Level.SECONDARY, "Thực hành cấu trúc dữ liệu và phân tích độ phức tạp của thuật toán."),
            new DemoTutor("Đinh Bảo Ngọc", "Nam Từ Liêm", TeachingMode.BOTH, 2, 140000,
                    "English", "Math", Level.SECONDARY, "Luyện giao tiếp và học từ vựng qua các tình huống ở trường."),
            new DemoTutor("Phan Thảo Vy", "Tây Hồ", TeachingMode.ONLINE, 5, 210000,
                    "History", "Literature", Level.HIGH_SCHOOL, "Luyện so sánh sự kiện lịch sử và lập dàn ý cho bài tự luận."),
            new DemoTutor("Trương Gia Bảo", "Bắc Từ Liêm", TeachingMode.IN_PERSON, 3, 170000,
                    "Chemistry", "Physics", Level.SECONDARY, "Ôn từng dạng bài tính theo phương trình phản ứng và kiểm tra đơn vị."));

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final TutorProfileRepository profiles;
    private final TutorSubjectRepository tutorSubjects;
    private final PasswordEncoder encoder;
    private final TutorAvailabilityRepository availability;
    private final BookingRequestRepository bookings;
    private final Clock clock;
    private final ObjectProvider<DemoClassrooms> classrooms;

    public DemoData(UserRepository users, SubjectRepository subjects, TutorProfileRepository profiles,
                    TutorSubjectRepository tutorSubjects, PasswordEncoder encoder,
                    TutorAvailabilityRepository availability, BookingRequestRepository bookings, Clock clock,
                    ObjectProvider<DemoClassrooms> classrooms) {
        this.classrooms = classrooms;
        this.bookings = bookings;
        this.clock = clock;
        this.availability = availability;
        this.users = users;
        this.subjects = subjects;
        this.profiles = profiles;
        this.tutorSubjects = tutorSubjects;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() != 0) {
            return;
        }
        var catalog = SUBJECT_NAMES.stream().collect(Collectors.toMap(name -> name, this::findOrCreateSubject));
        createAccount("Quản trị viên", "admin", Role.ADMIN);
        var student1 = createAccount("Nguyễn Gia Hân", "student1", Role.STUDENT);
        var student2 = createAccount("Đỗ Minh Khang", "student2", Role.STUDENT);
        var student3 = createAccount("Trần An Nhiên", "student3", Role.STUDENT);
        var student4 = createAccount("Lý Hoàng Long", "student4", Role.STUDENT);
        var student5 = createAccount("Võ Ngọc Lan", "student5", Role.STUDENT);
        var student6 = createAccount("Phạm Anh Tú", "student6", Role.STUDENT);
        var created = new ArrayList<TutorProfile>();
        for (int index = 0; index < TUTORS.size(); index++) {
            var tutor = TUTORS.get(index);
            int number = index + 1;
            // Keep tutor5 pending for the admin review walkthrough.
            var profile = createProfile(tutor, number, number != 5);
            created.add(profile);
            addSubject(profile, catalog.get(tutor.firstSubject()), Level.HIGH_SCHOOL);
            addSubject(profile, catalog.get(tutor.secondSubject()), tutor.secondLevel());
            int weekendStart = 8 + index % 6;
            addHours(profile, index < 6 ? DayOfWeek.SATURDAY : DayOfWeek.SUNDAY, weekendStart, weekendStart + 2);
            addHours(profile, DayOfWeek.values()[index % 5], 18, 21);
        }
        LocalDateTime thisHour = LocalDateTime.now(clock).truncatedTo(ChronoUnit.HOURS);
        // Yesterday's trial is ready for the student to confirm and rate during a live demo.
        pastTrial(student1, created.get(0), catalog.get("Math"), thisHour.minusDays(1), false, null, null);
        // Earlier, already-reviewed trials so ratings appear in search results from the start.
        pastTrial(student2, created.get(0), catalog.get("Math"), thisHour.minusDays(9), true, 5,
                "Giải thích dễ hiểu, có bài tập về nhà rõ ràng.");
        pastTrial(student1, created.get(1), catalog.get("English"), thisHour.minusDays(6), true, 4,
                "Buổi học đúng giờ, phát âm chuẩn.");
        pastTrial(student2, created.get(2), catalog.get("Chemistry"), thisHour.minusDays(4), true, 5, null);
        var biology = created.get(5);
        var physics = created.get(6);
        var literature = created.get(7);
        var computing = created.get(8);
        pastTrial(student3, biology, catalog.get("Biology"), thisHour.minusDays(12), true, 5,
                "Sơ đồ phả hệ giúp em hiểu cách xác định kiểu gen.");
        pastTrial(student4, biology, catalog.get("Biology"), thisHour.minusDays(5), true, 4,
                "Bài tập sát đề thi, em muốn có thêm thời gian chữa bài.");
        pastTrial(student5, physics, catalog.get("Physics"), thisHour.minusDays(8), true, 5,
                "Em đã biết cách đọc đồ thị vận tốc.");
        pastTrial(student6, literature, catalog.get("Literature"), thisHour.minusDays(3), true, 4,
                "Cô sửa từng đoạn và hướng dẫn em chọn dẫn chứng.");
        pastTrial(student3, computing, catalog.get("Computer Science"), thisHour.minusDays(2), true, 5,
                "Em đã tự viết được hàm tìm kiếm nhị phân.");
        request(student3, literature, catalog.get("Literature"), BookingStatus.PENDING, "Tối thứ tư lúc 19 giờ");
        request(student4, computing, catalog.get("Computer Science"), BookingStatus.ACCEPTED, "Chủ nhật lúc 10 giờ");
        request(student5, biology, catalog.get("Biology"), BookingStatus.DECLINED, "Chiều thứ sáu lúc 16 giờ");
        request(student6, physics, catalog.get("Physics"), BookingStatus.CANCELLED, "Chủ nhật lúc 8 giờ");
        classrooms.ifAvailable(DemoClassrooms::seed);
    }

    private void request(User student, TutorProfile tutor, Subject subject, BookingStatus status, String schedule) {
        bookings.save(booking(student, tutor, subject, status, schedule));
    }

    private BookingRequest booking(User student, TutorProfile tutor, Subject subject, BookingStatus status, String schedule) {
        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(subject);
        booking.setLevel(Level.HIGH_SCHOOL);
        booking.setPreferredSchedule(schedule);
        booking.setStatus(status);
        return booking;
    }

    private void pastTrial(User student, TutorProfile tutor, Subject subject, LocalDateTime start,
                           boolean reviewed, Integer rating, String comment) {
        var booking = booking(student, tutor, subject, BookingStatus.ACCEPTED, "Học thử, sau đó học 2 buổi mỗi tuần");
        booking.setProposedStart(start);
        booking.setMessage("Em muốn ôn lại kiến thức trước kỳ thi.");
        booking.setCreatedAt(start.minusDays(3));
        if (reviewed) {
            booking.setAttendanceConfirmedAt(start.plusHours(2));
            booking.setRating(rating);
            booking.setReviewComment(comment);
            booking.setRatedAt(start.plusHours(2));
        }
        bookings.save(booking);
    }

    private Subject findOrCreateSubject(String name) {
        return subjects.findByName(name).orElseGet(() -> {
            Subject subject = new Subject();
            subject.setName(name);
            return subjects.save(subject);
        });
    }

    private User createAccount(String name, String emailPrefix, Role role) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(emailPrefix + "@tutormatch.vn");
        user.setPasswordHash(encoder.encode("password123"));
        user.setRole(role);
        return users.save(user);
    }

    private TutorProfile createProfile(DemoTutor tutor, int number, boolean approved) {
        TutorProfile profile = new TutorProfile();
        profile.setUser(createAccount(tutor.name(), "tutor" + number, Role.TUTOR));
        profile.setDistrict(tutor.district());
        profile.setTeachingMode(tutor.mode());
        profile.setYearsExperience(tutor.years());
        profile.setHourlyRate(BigDecimal.valueOf(tutor.rate()));
        profile.setEducation("Tốt nghiệp đại học");
        profile.setExperience("Dạy kèm học sinh trung học và ôn thi theo mục tiêu của học sinh.");
        profile.setBio("Buổi đầu dành để xem lại kiến thức và thống nhất kế hoạch học.");
        if (approved) {
            profile.setApprovalStatus(ApprovalStatus.APPROVED);
            profile.setReviewedAt(LocalDateTime.now(clock));
        }
        return profiles.save(profile);
    }

    private void addSubject(TutorProfile profile, Subject subject, Level level) {
        TutorSubject tutorSubject = new TutorSubject();
        tutorSubject.setTutorProfile(profile);
        tutorSubject.setSubject(subject);
        tutorSubject.setLevel(level);
        tutorSubjects.save(tutorSubject);
    }

    private void addHours(TutorProfile profile, DayOfWeek day, int start, int end) {
        TutorAvailability slot = new TutorAvailability();
        slot.setTutorProfile(profile);
        slot.setDayOfWeek(day);
        slot.setStartHour(start);
        slot.setEndHour(end);
        availability.save(slot);
    }

    private record DemoTutor(String name, String district, TeachingMode mode, int years, int rate,
                             String firstSubject, String secondSubject, Level secondLevel, String bio) {
    }
}
