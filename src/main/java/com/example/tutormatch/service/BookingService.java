package com.example.tutormatch.service;
import com.example.tutormatch.classroom.ParticipantSchedule;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.BookingQueries;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.tutormatch.entity.TutorAvailability;
import com.example.tutormatch.repository.TutorAvailabilityRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BookingService {
    private final BookingRequestRepository bookings;
    private final BookingQueries bookingQueries;
    private final TutorAccountQueries accounts;
    private final UserRepository users;
    private final TutorProfileQueries profiles;
    private final TutorSubjectQueries subjects;
    private final TutorAvailabilityRepository availability;
    private final ParticipantSchedule participantSchedule;
    private final Clock clock;

    public static final int MAX_DAYS_AHEAD = 60;
    private static final DateTimeFormatter SLOT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    public BookingService(BookingRequestRepository bookings, BookingQueries bookingQueries,
                          TutorAccountQueries accounts, UserRepository users,
                          TutorProfileQueries profiles, TutorSubjectQueries subjects,
                          TutorAvailabilityRepository availability, ParticipantSchedule participantSchedule, Clock clock) {
        this.availability = availability;
        this.participantSchedule = participantSchedule;
        this.clock = clock;
        this.bookings = bookings;
        this.bookingQueries = bookingQueries;
        this.accounts = accounts;
        this.users = users;
        this.profiles = profiles;
        this.subjects = subjects;
    }

    @Transactional
    public void create(String email, Long tutorId, Long subjectId, Level level,
                       String preferredSchedule, String message) {
        create(email, tutorId, subjectId, level, preferredSchedule, message, null);
    }

    @Transactional
    public void create(String email, Long tutorId, Long subjectId, Level level,
                       String preferredSchedule, String message, LocalDateTime proposedStart) {
        User student = accounts.lockByEmail(email).orElseThrow(BookingService::forbidden);
        requireRole(student, Role.STUDENT);
        String schedule = preferredSchedule == null ? "" : preferredSchedule.strip();
        if (schedule.isEmpty() && proposedStart != null) {
            schedule = "Học thử lúc " + proposedStart.format(SLOT);
        }
        String note = message == null ? "" : message.strip();
        if (schedule.isEmpty() || schedule.length() > 255 || note.length() > 1000) {
            throw new IllegalArgumentException("Chọn giờ học thử hoặc nhập lịch mong muốn (tối đa 255 ký tự); lời nhắn tối đa 1.000 ký tự.");
        }

        TutorProfile tutor = profiles.findPublicById(tutorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!tutor.isAcceptingRequests()) {
            throw new IllegalArgumentException("Gia sư đang tạm ngừng nhận học viên mới.");
        }
        TutorSubject offering = subjects.findByTutorProfileIdAndSubjectIdAndLevel(tutorId, subjectId, level)
                .orElseThrow(() -> new IllegalArgumentException("Hãy chọn môn học và cấp học mà gia sư đang dạy."));
        if (bookingQueries.existsByStudentIdAndTutorIdAndStatus(student.getId(), tutorId, BookingStatus.PENDING)) {
            throw new IllegalArgumentException("Bạn đã gửi một yêu cầu đang chờ gia sư trả lời.");
        }
        if (proposedStart != null) {
            validateTrialTime(tutorId, proposedStart);
        }

        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(offering.getSubject());
        booking.setLevel(offering.getLevel());
        booking.setPreferredSchedule(schedule);
        booking.setMessage(note);
        booking.setProposedStart(proposedStart);
        booking.setStatus(BookingStatus.PENDING);
        bookings.save(booking);
    }

    // Read the current reservations after taking the participant locks, including on MySQL.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void respond(String email, Long id, boolean accept) {
        User tutor = account(email, Role.TUTOR);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getTutor().getUser().getId().equals(tutor.getId())) {
            throw forbidden();
        }
        if (accept && booking.getProposedStart() != null && booking.getStatus() == BookingStatus.PENDING) {
            participantSchedule.lockParticipants(booking);
            LocalDateTime start = booking.getProposedStart();
            LocalDateTime end = booking.getProposedEnd();
            if (!start.isAfter(LocalDateTime.now(clock))) {
                throw new IllegalArgumentException("Giờ học thử này đã qua. Hãy từ chối để học viên chọn giờ khác.");
            }
            if (!fitsWeeklyHours(booking.getTutor().getId(), start)) {
                throw new IllegalArgumentException("Giờ học thử không còn nằm trong giờ dạy hằng tuần của bạn.");
            }
            if (participantSchedule.overlaps(List.of(tutor.getId()), start, end)) {
                throw new IllegalArgumentException("Bạn đã nhận một buổi học khác vào giờ này.");
            }
            if (participantSchedule.overlaps(List.of(booking.getStudent().getId()), start, end)) {
                throw new IllegalArgumentException("Học viên đã có buổi học khác vào giờ này.");
            }
        }
        transition(booking, accept ? BookingStatus.ACCEPTED : BookingStatus.DECLINED);
    }

    private void validateTrialTime(Long tutorId, LocalDateTime start) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (start.getMinute() != 0 || start.getSecond() != 0 || start.getNano() != 0) {
            throw new IllegalArgumentException("Giờ học thử phải bắt đầu đúng giờ.");
        }
        if (!start.isAfter(now) || start.isAfter(now.plusDays(MAX_DAYS_AHEAD))) {
            throw new IllegalArgumentException("Hãy chọn giờ học thử trong vòng " + MAX_DAYS_AHEAD + " ngày tới.");
        }
        if (!fitsWeeklyHours(tutorId, start)) {
            throw new IllegalArgumentException("Giờ học thử phải nằm trong giờ dạy hằng tuần của gia sư.");
        }
        if (bookingQueries.existsByTutorIdAndStatusAndProposedStart(tutorId, BookingStatus.ACCEPTED, start)) {
            throw new IllegalArgumentException("Gia sư đã có buổi học vào giờ này. Hãy chọn giờ khác.");
        }
    }

    /** A tutor with no published hours accepts any hour; otherwise the whole trial must fit one window. */
    private boolean fitsWeeklyHours(Long tutorId, LocalDateTime start) {
        List<TutorAvailability> hours = availability.findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(tutorId);
        int hour = start.getHour();
        return hours.isEmpty() || hours.stream().anyMatch(slot -> slot.getDayOfWeek() == start.getDayOfWeek()
                && slot.getStartHour() <= hour && hour + BookingRequest.TRIAL_HOURS <= slot.getEndHour());
    }

    @Transactional
    public void cancel(String email, Long id) {
        User student = account(email, Role.STUDENT);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getStudent().getId().equals(student.getId())) {
            throw forbidden();
        }
        transition(booking, BookingStatus.CANCELLED);
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    /** The student confirms that an accepted trial took place once its hour has ended. */
    @Transactional
    public void confirmAttendance(String email, Long id) {
        BookingRequest booking = ownStudentBooking(email, id);
        if (!booking.isFinishedBy(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("Bạn chỉ có thể xác nhận sau khi buổi học thử đã kết thúc.");
        }
        if (booking.getAttendanceConfirmedAt() != null) {
            throw new IllegalArgumentException("Bạn đã xác nhận buổi học này.");
        }
        booking.setAttendanceConfirmedAt(LocalDateTime.now(clock));
    }

    /** One verified review per attended trial: 1–5 stars and an optional comment. */
    @Transactional
    public void review(String email, Long id, int rating, String comment) {
        BookingRequest booking = ownStudentBooking(email, id);
        if (booking.getAttendanceConfirmedAt() == null) {
            throw new IllegalArgumentException("Hãy xác nhận đã học trước khi đánh giá.");
        }
        if (booking.getRating() != null) {
            throw new IllegalArgumentException("Bạn đã đánh giá buổi học này.");
        }
        String text = comment == null ? "" : comment.strip();
        if (rating < 1 || rating > 5 || text.length() > 500) {
            throw new IllegalArgumentException("Chọn từ 1 đến 5 sao; nhận xét tối đa 500 ký tự.");
        }
        booking.setRating(rating);
        booking.setReviewComment(text.isEmpty() ? null : text);
        booking.setRatedAt(LocalDateTime.now(clock));
    }

    /** After the trial has ended, the tutor records what was covered and what to practise next. */
    @Transactional
    public void recap(String email, Long id, String covered, String homework) {
        User tutor = account(email, Role.TUTOR);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getTutor().getUser().getId().equals(tutor.getId())) {
            throw forbidden();
        }
        if (!booking.isFinishedBy(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("Bạn có thể ghi tóm tắt sau khi buổi học thử kết thúc.");
        }
        String what = covered == null ? "" : covered.strip();
        String next = homework == null ? "" : homework.strip();
        if (what.isEmpty() || what.length() > 1000 || next.length() > 1000) {
            throw new IllegalArgumentException("Nhập nội dung đã học (tối đa 1.000 ký tự); bài tập tối đa 1.000 ký tự.");
        }
        booking.setRecapCovered(what);
        booking.setRecapHomework(next.isEmpty() ? null : next);
        booking.setRecapAt(LocalDateTime.now(clock));
    }

    private BookingRequest ownStudentBooking(String email, Long id) {
        User student = account(email, Role.STUDENT);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getStudent().getId().equals(student.getId())) {
            throw forbidden();
        }
        return booking;
    }

    /** Returns an accepted, dated trial that the signed-in student or tutor takes part in. */
    @Transactional(readOnly = true)
    public BookingRequest participantTrial(String email, Long id) {
        User user = users.findByEmail(email).filter(User::isEnabled).orElseThrow(BookingService::forbidden);
        BookingRequest booking = bookingQueries.findWithPeopleById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean participant = booking.getStudent().getId().equals(user.getId())
                || booking.getTutor().getUser().getId().equals(user.getId());
        if (!participant) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (booking.getStatus() != BookingStatus.ACCEPTED || booking.getProposedStart() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chỉ buổi học thử đã được chấp nhận mới có lịch.");
        }
        return booking;
    }

    @Transactional(readOnly = true)
    public List<BookingRequest> forStudent(String email) {
        return bookingQueries.findByStudentIdOrderByCreatedAtDesc(account(email, Role.STUDENT).getId());
    }

    @Transactional(readOnly = true)
    public List<BookingRequest> forTutor(String email) {
        return bookingQueries.findByTutorUserIdOrderByCreatedAtDesc(account(email, Role.TUTOR).getId());
    }

    private BookingRequest findForUpdate(Long id) {
        return bookingQueries.lockById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void transition(BookingRequest booking, BookingStatus status) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Yêu cầu này đã được xử lý.");
        }
        booking.setStatus(status);
        bookings.save(booking);
    }

    private User account(String email, Role role) {
        User user = users.findByEmail(email).orElseThrow(BookingService::forbidden);
        requireRole(user, role);
        return user;
    }

    private static void requireRole(User user, Role role) {
        if (user.getRole() != role || !user.isEnabled()) {
            throw forbidden();
        }
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
