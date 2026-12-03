package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.repository.BookingQueries;
import com.example.tutormatch.repository.BookingRequestRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class ClassroomService {
    static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private final BookingQueries queries;
    private final BookingRequestRepository bookings;
    private final EntityManager entityManager;
    private final Lessons lessons;
    private final Goals goals;
    private final Assignments assignments;
    private final Messages messages;
    private final StudyEntries studyEntries;
    private final Flashcards cards;
    private final TutorReviews reviews;

    public record Day(LocalDate date, int minutes) {}
    public record Progress(List<Day> days, int weeklyMinutes, int peak, long achieved, int totalGoals,
                           long completedLessons, long submitted, int totalAssignments) {}

    @Transactional(readOnly = true)
    public BookingRequest room(long roomId, String email) {
        return participant(bookings.findById(roomId).orElseThrow(ClassroomService::missing), email);
    }

    private BookingRequest edit(long roomId, String email) {
        return participant(queries.lockById(roomId).orElseThrow(ClassroomService::missing), email);
    }

    private BookingRequest participant(BookingRequest booking, String email) {
        if (booking.getStatus() != BookingStatus.ACCEPTED ||
                !(isTutor(booking, email) || booking.getStudent().getEmail().equals(email))) throw missing();
        return booking;
    }

    static boolean isTutor(BookingRequest booking, String email) {
        return booking.getTutor().getUser().getEmail().equals(email);
    }

    private BookingRequest editAs(long roomId, String email, boolean tutor) {
        var booking = edit(roomId, email);
        if (isTutor(booking, email) != tutor) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return booking;
    }

    static LocalDate today() { return LocalDate.now(VIETNAM); }
    static LocalDateTime now() { return LocalDateTime.now(VIETNAM); }

    private static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lớp học hoặc nội dung này.");
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }

    static String text(String raw, int limit) {
        String value = raw == null ? "" : raw.strip();
        require(!value.isBlank() && value.length() <= limit, "Vui lòng nhập nội dung từ 1 đến " + limit + " ký tự.");
        return value;
    }

    static <T extends ClassroomItem> T item(T item, BookingRequest booking, String title, int length) {
        item.setBooking(booking);
        item.setText(text(title, length));
        return item;
    }

    private <T extends ClassroomItem> T find(ClassroomRepository<T> repo, long room, long id) {
        return repo.findByBookingIdAndId(room, id).orElseThrow(ClassroomService::missing);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void schedule(long room, String email, String topic, LocalDateTime start, int minutes) {
        var booking = editAs(room, email, true);
        require(start.isAfter(now()) && start.isBefore(now().plusYears(2)), "Chọn giờ bắt đầu trong hai năm tới.");
        require(minutes >= 15 && minutes <= 240, "Buổi học cần kéo dài từ 15 đến 240 phút.");
        var end = start.plusMinutes(minutes);
        // Separate bookings can share either participant. Lock both calendars in a stable order.
        var participants = List.of(booking.getStudent(), booking.getTutor().getUser()).stream()
                .sorted(java.util.Comparator.comparing(com.example.tutormatch.entity.User::getId)).toList();
        for (var person : participants) entityManager.lock(person, LockModeType.PESSIMISTIC_WRITE);
        require(lessons.overlaps(booking.getStudent().getId(), booking.getTutor().getId(), start, end) == 0,
                "Gia sư hoặc học viên đã có buổi học trùng giờ.");
        var lesson = item(new Lesson(), booking, topic, 160);
        lesson.setStartsAt(start);
        lesson.setEndsAt(end);
        lessons.save(lesson);
    }

    public void cancelLesson(long room, String email, long id) {
        editAs(room, email, true);
        var lesson = find(lessons, room, id);
        require(lesson.getStartsAt().isAfter(now()), "Chỉ có thể hủy buổi học chưa bắt đầu.");
        lessons.delete(lesson);
    }

    public void completeLesson(long room, String email, long id) {
        editAs(room, email, true);
        var lesson = find(lessons, room, id);
        require(!lesson.getEndsAt().isAfter(now()), "Chỉ có thể xác nhận sau khi buổi học kết thúc.");
        lesson.setCompleted(true);
    }

    public void addGoal(long room, String email, String title) {
        goals.save(item(new LearningGoal(), edit(room, email), title, 180));
    }

    public void markGoal(long room, String email, long id, boolean achieved) {
        edit(room, email);
        find(goals, room, id).setAchieved(achieved);
    }

    public void assign(long room, String email, String title, LocalDate due) {
        var assignment = item(new Homework(), editAs(room, email, true), title, 1000);
        require(!due.isBefore(today()), "Hạn nộp sớm nhất là hôm nay.");
        assignment.setDueDate(due);
        assignments.save(assignment);
    }

    public void submit(long room, String email, long id, String answer) {
        editAs(room, email, false);
        var assignment = find(assignments, room, id);
        require(assignment.getFeedback() == null, "Gia sư đã nhận xét bài này.");
        assignment.setSubmission(text(answer, 2000));
    }

    public void feedback(long room, String email, long id, String feedback) {
        editAs(room, email, true);
        var assignment = find(assignments, room, id);
        require(assignment.getSubmission() != null, "Học viên chưa nộp bài.");
        assignment.setFeedback(text(feedback, 2000));
    }

    public void post(long room, String email, String body) {
        var booking = edit(room, email);
        var message = item(new ClassMessage(), booking, body, 1000);
        message.setFromTutor(isTutor(booking, email));
        message.setPostedAt(now());
        messages.save(message);
    }

    public void study(long room, String email, String topic, LocalDate date, int minutes) {
        var entry = item(new StudyEntry(), editAs(room, email, false), topic, 240);
        require(!date.isAfter(today()), "Ngày tự học không thể ở tương lai.");
        require(minutes >= 1 && minutes <= 720, "Nhập thời lượng từ 1 đến 720 phút.");
        entry.setStudiedOn(date);
        entry.setMinutes(minutes);
        studyEntries.save(entry);
    }

    public void addCard(long room, String email, String question, String answer) {
        var card = item(new Flashcard(), edit(room, email), question, 300);
        card.setAnswer(text(answer, 1000));
        card.setDueDate(today());
        cards.save(card);
    }

    public void rateCard(long room, String email, long id, boolean recalled) {
        editAs(room, email, false);
        var card = find(cards, room, id);
        require(!card.getDueDate().isAfter(today()), "Thẻ này đã được ôn trong hôm nay.");
        int interval = recalled ? Math.min(30, Math.max(2, card.getIntervalDays() * 2)) : 1;
        card.setIntervalDays(interval);
        card.setDueDate(today().plusDays(interval));
    }

    public void review(long room, String email, int stars, String comment) {
        var booking = editAs(room, email, false);
        require(lessons.existsByBookingIdAndCompletedTrue(room), "Cần hoàn thành một buổi học trước khi đánh giá.");
        require(stars >= 1 && stars <= 5, "Chọn từ 1 đến 5 sao.");
        var review = item(reviews.findByBookingId(room).orElseGet(TutorReview::new), booking, comment, 500);
        review.setStars(stars);
        reviews.save(review);
    }

    @Transactional(readOnly = true)
    public Progress progress(long room) {
        var today = today();
        var totals = studyEntries.dailyTotals(room, today.minusDays(6), today);
        var minutesByDate = totals.stream().collect(java.util.stream.Collectors.toMap(
                StudyEntries.DailyMinutes::getDate, value -> value.getMinutes().intValue()));
        var days = IntStream.range(0, 7).mapToObj(i -> today.minusDays(6 - i))
                .map(date -> new Day(date, minutesByDate.getOrDefault(date, 0))).toList();
        var milestones = goals.findByBookingIdOrderById(room);
        var work = assignments.findByBookingIdOrderByDueDateAscIdAsc(room);
        return new Progress(days, days.stream().mapToInt(Day::minutes).sum(),
                Math.max(1, days.stream().mapToInt(Day::minutes).max().orElse(0)),
                milestones.stream().filter(LearningGoal::isAchieved).count(), milestones.size(),
                lessons.countByBookingIdAndCompletedTrue(room),
                work.stream().filter(h -> h.getSubmission() != null).count(), work.size());
    }

    @Transactional(readOnly = true)
    public List<TutorReview> publicReviews(long tutorId) {
        return reviews.published(tutorId);
    }
}
