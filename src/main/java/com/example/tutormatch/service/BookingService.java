package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.BookingQueries;

import com.example.tutormatch.entity.ApprovalStatus;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookingService {
    private final BookingRequestRepository bookings;
    private final BookingQueries bookingQueries;
    private final TutorAccountQueries accounts;
    private final UserRepository users;
    private final TutorProfileQueries profiles;
    private final TutorSubjectQueries subjects;

    public BookingService(BookingRequestRepository bookings, BookingQueries bookingQueries,
                          TutorAccountQueries accounts, UserRepository users,
                          TutorProfileQueries profiles, TutorSubjectQueries subjects) {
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
        User student = accounts.lockByEmail(email).orElseThrow(BookingService::forbidden);
        requireRole(student, Role.STUDENT);
        String schedule = preferredSchedule.strip();
        String note = message.strip();
        if (schedule.isEmpty() || schedule.length() > 255 || note.length() > 1000) {
            throw new IllegalArgumentException("Nhập lịch học tối đa 255 ký tự và lời nhắn tối đa 1.000 ký tự.");
        }

        TutorProfile tutor = profiles.findWithUserById(tutorId)
                .filter(BookingService::isPublic)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        TutorSubject offering = subjects.findByTutorProfileIdAndSubjectIdAndLevel(tutorId, subjectId, level)
                .orElseThrow(() -> new IllegalArgumentException("Hãy chọn môn học và cấp học mà gia sư đang dạy."));
        if (bookingQueries.existsByStudentIdAndTutorIdAndStatus(student.getId(), tutorId, BookingStatus.PENDING)) {
            throw new IllegalArgumentException("Bạn đã gửi một yêu cầu đang chờ gia sư trả lời.");
        }

        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(offering.getSubject());
        booking.setLevel(offering.getLevel());
        booking.setPreferredSchedule(schedule);
        booking.setMessage(note);
        booking.setStatus(BookingStatus.PENDING);
        bookings.save(booking);
    }

    @Transactional
    public void respond(String email, Long id, boolean accept) {
        User tutor = account(email, Role.TUTOR);
        BookingRequest booking = findForUpdate(id);
        if (!booking.getTutor().getUser().getId().equals(tutor.getId())) {
            throw forbidden();
        }
        transition(booking, accept ? BookingStatus.ACCEPTED : BookingStatus.DECLINED);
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

    static boolean isPublic(TutorProfile tutor) {
        return tutor.getApprovalStatus() == ApprovalStatus.APPROVED && tutor.getUser().isEnabled();
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
