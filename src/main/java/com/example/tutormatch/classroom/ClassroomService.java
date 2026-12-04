package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingQueries;
import com.example.tutormatch.repository.BookingRequestRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
public class ClassroomService implements TutorRatings {
    static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private final Clock clock;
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
                           long completedLessons, long submitted, int totalAssignments, int streak) {
        public int goalPercent() { return totalGoals == 0 ? 0 : Math.round(100f * achieved / totalGoals); }
        public int submissionPercent() { return totalAssignments == 0 ? 0 : Math.round(100f * submitted / totalAssignments); }
    }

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

    LocalDate today() { return LocalDate.now(clock); }
    LocalDateTime now() { return LocalDateTime.now(clock); }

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
        require(start.isAfter(now()), "Giờ bắt đầu phải ở tương lai.");
        require(start.isBefore(now().plusYears(2)), "Chọn giờ bắt đầu trong hai năm tới.");
        require(minutes >= 15 && minutes <= 240, "Buổi học cần kéo dài từ 15 đến 240 phút.");
        var end = start.plusMinutes(minutes);
        // Separate bookings can share either participant. Lock both calendars in a stable order.
        var participants = List.of(booking.getStudent(), booking.getTutor().getUser()).stream()
                .sorted(Comparator.comparing(User::getId)).toList();
        for (var person : participants) entityManager.lock(person, LockModeType.PESSIMISTIC_WRITE);
        require(lessons.overlaps(participants.stream().map(User::getId).toList(), start, end) == 0,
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
        var booking = edit(room, email);
        var lesson = find(lessons, room, id);
        require(!lesson.getEndsAt().isAfter(now()), "Chỉ có thể xác nhận sau khi buổi học kết thúc.");
        if (isTutor(booking, email)) {
            if (lesson.getTutorConfirmedAt() == null) lesson.setTutorConfirmedAt(now());
        } else if (lesson.getStudentConfirmedAt() == null) {
            lesson.setStudentConfirmedAt(now());
        }
        if (lesson.getTutorConfirmedAt() != null && lesson.getStudentConfirmedAt() != null) lesson.setCompleted(true);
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
        require(!due.isBefore(today()) && due.getYear() <= 9999, "Chọn hạn nộp từ hôm nay đến năm 9999.");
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

    public record Attention(long messages, long homework, long cards) {}

    @Transactional(readOnly = true)
    public Attention attention(long room, String email) {
        boolean tutor = isTutor(room(room, email), email);
        return new Attention(messages.countByBookingIdAndFromTutorAndReadAtIsNull(room, !tutor),
                tutor ? assignments.countByBookingIdAndSubmissionIsNotNullAndFeedbackIsNull(room)
                      : assignments.countByBookingIdAndSubmissionIsNull(room),
                tutor ? 0 : cards.countByBookingIdAndDueDateLessThanEqual(room, today()));
    }

    public void markSeen(long room, String email, List<Long> ids) {
        var booking = room(room, email);
        if (ids.isEmpty() || ids.size() > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        messages.markSeen(room, !isTutor(booking, email), ids, now());
    }

    public void readMessages(long room, String email, long through) {
        var booking = room(room, email);
        var lastVisible = find(messages, room, through);
        messages.markRead(room, !isTutor(booking, email), lastVisible.getId(), now());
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
        require(!date.isAfter(today()) && date.getYear() >= 1000, "Chọn ngày tự học từ năm 1000 đến hôm nay.");
        require(minutes >= 1 && minutes <= 720, "Nhập thời lượng từ 1 đến 720 phút.");
        entry.setStudiedOn(date);
        entry.setMinutes(minutes);
        studyEntries.save(entry);
    }

    public void removeCard(long room, String email, long id) {
        edit(room, email);
        cards.delete(find(cards, room, id));
    }

    public void removeStudy(long room, String email, long id) {
        editAs(room, email, false);
        studyEntries.delete(find(studyEntries, room, id));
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

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void review(long room, String email, int stars, String comment) {
        var booking = editAs(room, email, false);
        require(lessons.existsByBookingStudentIdAndBookingTutorIdAndCompletedTrue(
                booking.getStudent().getId(), booking.getTutor().getId()), "Cần hoàn thành một buổi học trước khi đánh giá.");
        require(stars >= 1 && stars <= 5, "Chọn từ 1 đến 5 sao.");
        String note = text(comment, 500);
        entityManager.lock(booking.getStudent(), LockModeType.PESSIMISTIC_WRITE);
        var review = reviews.findFirstByBookingStudentIdAndBookingTutorIdOrderByIdDesc(
                booking.getStudent().getId(), booking.getTutor().getId()).orElseGet(TutorReview::new);
        if (review.getId() != null && (review.getStars() != stars || !note.equals(review.getText()))) {
            review.setEditedAt(now());
        }
        if (review.getId() == null) review.setBooking(booking);
        review.setText(note);
        review.setStars(stars);
        reviews.save(review);
    }

    @Transactional(readOnly = true)
    public Progress progress(long room) {
        var today = today();
        var totals = studyEntries.dailyTotals(room, today.minusDays(6), today);
        var minutesByDate = totals.stream().collect(Collectors.toMap(
                StudyEntries.DailyMinutes::getDate, value -> value.getMinutes().intValue()));
        var days = IntStream.range(0, 7).mapToObj(i -> today.minusDays(6 - i))
                .map(date -> new Day(date, minutesByDate.getOrDefault(date, 0))).toList();
        var milestones = goals.findByBookingIdOrderById(room);
        var work = assignments.findByBookingIdOrderByDueDateAscIdAsc(room);
        return new Progress(days, days.stream().mapToInt(Day::minutes).sum(),
                Math.max(1, days.stream().mapToInt(Day::minutes).max().orElse(0)),
                milestones.stream().filter(LearningGoal::isAchieved).count(), milestones.size(),
                lessons.countByBookingIdAndCompletedTrue(room),
                work.stream().filter(h -> h.getSubmission() != null).count(), work.size(), streak(studyEntries.studyDates(room, today), today));
    }

    @Transactional(readOnly = true)
    public Map<Long, Rating> ratings(Collection<TutorProfile> tutors) {
        if (tutors.isEmpty()) return Map.of();
        var ids = tutors.stream().map(TutorProfile::getId).toList();
        return reviews.ratings(ids).stream().collect(Collectors.toMap(TutorReviews.Rating::getTutorId,
                r -> new Rating(r.getAverage(), r.getVotes())));
    }

    static int streak(List<LocalDate> dates, LocalDate today) {
        if (dates.isEmpty() || dates.get(0).isBefore(today.minusDays(1))) return 0;
        var latest = dates.get(0);
        int length = 0;
        for (var date : dates) {
            if (!date.equals(latest.minusDays(length))) break;
            length++;
        }
        return length;
    }



    @Transactional(readOnly = true)
    public List<TutorReview> publicReviews(long tutorId) {
        return reviews.published(tutorId);
    }
}
