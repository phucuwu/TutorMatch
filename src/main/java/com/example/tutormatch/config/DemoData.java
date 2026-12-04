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
            new DemoTutor("Nguyễn Minh Anh", "Hà Nội", TeachingMode.BOTH, 4, 220000, 0, 1),
            new DemoTutor("Trần Quốc Bảo", "TP. Hồ Chí Minh", TeachingMode.ONLINE, 3, 180000, 4, 5),
            new DemoTutor("Lê Thu Hà", "Đà Nẵng", TeachingMode.IN_PERSON, 5, 250000, 2, 3),
            new DemoTutor("Phạm Đức Huy", "Hà Nội", TeachingMode.ONLINE, 2, 160000, 7, 0),
            new DemoTutor("Vũ Khánh Linh", "TP. Hồ Chí Minh", TeachingMode.BOTH, 3, 200000, 6, 5));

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
        var catalog = SUBJECT_NAMES.stream().map(this::findOrCreateSubject).toList();
        createAccount("Quản trị viên", "admin", Role.ADMIN);
        var student1 = createAccount("Nguyễn Gia Hân", "student1", Role.STUDENT);
        var student2 = createAccount("Đỗ Minh Khang", "student2", Role.STUDENT);
        var created = new ArrayList<TutorProfile>();
        for (int index = 0; index < TUTORS.size(); index++) {
            var tutor = TUTORS.get(index);
            var profile = createProfile(tutor, index + 1, index < 4);
            created.add(profile);
            addSubject(profile, catalog.get(tutor.firstSubject()), Level.HIGH_SCHOOL);
            addSubject(profile, catalog.get(tutor.secondSubject()), Level.SECONDARY);
            addHours(profile, DayOfWeek.SATURDAY, 8 + index, 10 + index);
            addHours(profile, DayOfWeek.values()[index % 5], 18, 21);
        }
        LocalDateTime thisHour = LocalDateTime.now(clock).truncatedTo(ChronoUnit.HOURS);
        // Yesterday's trial is ready for the student to confirm and rate during a live demo.
        pastTrial(student1, created.get(0), catalog.get(0), thisHour.minusDays(1), false, null, null);
        // Earlier, already-reviewed trials so ratings appear in search results from the start.
        pastTrial(student2, created.get(0), catalog.get(0), thisHour.minusDays(9), true, 5,
                "Giải thích dễ hiểu, có bài tập về nhà rõ ràng.");
        pastTrial(student1, created.get(1), catalog.get(4), thisHour.minusDays(6), true, 4,
                "Buổi học đúng giờ, phát âm chuẩn.");
        pastTrial(student2, created.get(2), catalog.get(2), thisHour.minusDays(4), true, 5, null);
        classrooms.ifAvailable(DemoClassrooms::seed);
    }

    private void pastTrial(User student, TutorProfile tutor, Subject subject, LocalDateTime start,
                           boolean reviewed, Integer rating, String comment) {
        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(subject);
        booking.setLevel(Level.HIGH_SCHOOL);
        booking.setProposedStart(start);
        booking.setPreferredSchedule("Học thử, sau đó học 2 buổi mỗi tuần");
        booking.setMessage("Em muốn ôn lại kiến thức trước kỳ thi.");
        booking.setStatus(BookingStatus.ACCEPTED);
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
        profile.setCity(tutor.city());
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

    private record DemoTutor(String name, String city, TeachingMode mode, int years, int rate,
                             int firstSubject, int secondSubject) {
    }
}
