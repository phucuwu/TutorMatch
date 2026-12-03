package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.UserRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoClassrooms {
    private final BookingRequestRepository bookings;
    private final TutorProfileQueries profiles;
    private final SubjectRepository subjects;
    private final UserRepository users;
    private final Lessons lessons;
    private final Goals goals;
    private final ClassroomService classroom;

    @Transactional
    public void seed() {
        var student = users.findByEmail("student1@tutormatch.vn").orElseThrow();
        var math = room(student, "tutor1@tutormatch.vn", "Math");
        var english = room(student, "tutor2@tutormatch.vn", "English");
        LocalDate today = classroom.today();
        lesson(math, "Đọc đồ thị hàm số", today.minusDays(2), true);
        lesson(math, "Tìm đỉnh của parabol", today.plusDays(1), false);
        lesson(english, "Luyện phát âm động từ quá khứ", today.minusDays(1), false);
        lesson(english, "Kể chuyện bằng thì quá khứ", today.plusDays(2), false);
        String tutor = math.getTutor().getUser().getEmail();
        String learner = student.getEmail();
        var goal = ClassroomService.item(new LearningGoal(), math, "Đọc được tọa độ đỉnh từ đồ thị", 180);
        goal.setAchieved(true);
        goals.save(goal);
        classroom.addGoal(math.getId(), tutor, "Tự vẽ parabol khi biết ba điểm");
        classroom.assign(math.getId(), tutor, "Vẽ đồ thị y = x² − 4x + 3 và tìm tọa độ đỉnh.", today.plusDays(2));
        classroom.assign(english.getId(), english.getTutor().getUser().getEmail(),
                "Viết 5 câu kể lại một buổi học bằng tiếng Anh.", today.plusDays(1));
        classroom.study(math.getId(), learner, "Đọc đồ thị và xác định trục đối xứng", today.minusDays(3), 25);
        classroom.study(math.getId(), learner, "Vẽ ba đồ thị trong vở bài tập", today.minusDays(1), 45);
        classroom.addCard(math.getId(), tutor, "Parabol y = x² − 4x + 3 có trục đối xứng nào?", "Đường thẳng x = 2.");
        classroom.addCard(math.getId(), tutor, "Khi nào parabol y = ax² + bx + c mở lên?", "Khi a > 0.");
        classroom.post(math.getId(), tutor, "Em thử tìm trục đối xứng trước khi vẽ đồ thị nhé.");
    }

    private BookingRequest room(User student, String tutor, String subject) {
        var booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(profiles.findByUserId(users.findByEmail(tutor).orElseThrow().getId()).orElseThrow());
        booking.setSubject(subjects.findByName(subject).orElseThrow());
        booking.setLevel(Level.HIGH_SCHOOL);
        booking.setStatus(BookingStatus.ACCEPTED);
        booking.setPreferredSchedule("19:00 theo giờ Việt Nam");
        return bookings.save(booking);
    }

    private void lesson(BookingRequest booking, String topic, LocalDate day, boolean completed) {
        var lesson = ClassroomService.item(new Lesson(), booking, topic, 160);
        lesson.setStartsAt(day.atTime(19, 0));
        lesson.setEndsAt(day.atTime(20, 0));
        lesson.setCompleted(completed);
        if (day.isBefore(classroom.today())) lesson.setTutorConfirmedAt(lesson.getEndsAt());
        if (completed) lesson.setStudentConfirmedAt(lesson.getEndsAt());
        lessons.save(lesson);
    }
}
