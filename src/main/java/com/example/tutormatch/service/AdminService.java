package com.example.tutormatch.service;
import com.example.tutormatch.repository.AdminUserQueries;
import com.example.tutormatch.repository.AdminTutorQueries;
import com.example.tutormatch.repository.AdminSubjectQueries;
import com.example.tutormatch.exception.AdminRuleException;
import com.example.tutormatch.repository.AdminBookingQueries;
import com.example.tutormatch.repository.ProfileReviewRepository;
import com.example.tutormatch.entity.ProfileReview;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.repository.TutorSubjectQueries;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private static final int PAGE_SIZE = 15;
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final AdminUserQueries userQueries;
    private final AdminTutorQueries tutorQueries;
    private final AdminSubjectQueries subjectQueries;
    private final AdminBookingQueries bookingQueries;
    private final TutorSubjectQueries tutorSubjects;
    private final ProfileReviewRepository reviews;

    AdminService(UserRepository users, SubjectRepository subjects, AdminUserQueries userQueries,
                 AdminTutorQueries tutorQueries, AdminSubjectQueries subjectQueries,
                 AdminBookingQueries bookingQueries, TutorSubjectQueries tutorSubjects,
                 ProfileReviewRepository reviews) {
        this.reviews = reviews;
        this.users = users;
        this.subjects = subjects;
        this.userQueries = userQueries;
        this.tutorQueries = tutorQueries;
        this.subjectQueries = subjectQueries;
        this.bookingQueries = bookingQueries;
        this.tutorSubjects = tutorSubjects;
    }

    public Overview overview() {
        Map<BookingStatus, Long> counts = new EnumMap<>(BookingStatus.class);
        for (BookingStatus status : BookingStatus.values()) {
            counts.put(status, 0L);
        }
        bookingQueries.countByStatus().forEach(row -> counts.put(row.getStatus(), row.getTotal()));
        return new Overview(userQueries.countByRole(Role.STUDENT), userQueries.countByRole(Role.TUTOR),
                tutorQueries.countByApprovalStatus(ApprovalStatus.PENDING), counts);
    }

    public List<TutorProfile> tutors(ApprovalStatus status) {
        return tutorQueries.list(status, ApprovalStatus.PENDING);
    }

    public TutorReview tutorReview(Long id) {
        TutorProfile profile = tutorQueries.findById(id).orElse(null);
        return profile == null ? null
                : new TutorReview(profile, tutorSubjects.findByTutorProfileIdOrderBySubjectNameAscLevelAsc(id),
                        reviews.findByTutorProfileIdOrderByDecidedAtDescIdDesc(id));
    }

    @Transactional
    public void approve(Long id, String actorEmail) {
        review(id, ApprovalStatus.APPROVED, null, actorEmail);
    }

    @Transactional
    public void reject(Long id, String reason, String actorEmail) {
        review(id, ApprovalStatus.REJECTED,
                validatedText(reason, 2000, "Lý do từ chối phải có từ 1 đến 2000 ký tự."), actorEmail);
    }

    private void review(Long id, ApprovalStatus status, String reason, String actorEmail) {
        TutorProfile profile = tutorQueries.findForReview(id)
                .orElseThrow(() -> new AdminRuleException("Không tìm thấy hồ sơ gia sư."));
        if (profile.getApprovalStatus() != ApprovalStatus.PENDING) {
            throw new AdminRuleException("Chỉ có thể xử lý hồ sơ đang chờ duyệt.");
        }
        profile.setApprovalStatus(status);
        profile.setRejectionReason(reason);
        profile.setReviewedAt(LocalDateTime.now(com.example.tutormatch.config.TimeConfig.ZONE));
        ProfileReview entry = new ProfileReview();
        entry.setTutorProfile(profile);
        entry.setReviewer(actorEmail == null ? null : users.findByEmail(actorEmail).orElse(null));
        entry.setDecision(status);
        entry.setReason(reason);
        entry.setDecidedAt(profile.getReviewedAt());
        reviews.save(entry);
    }

    public Page<User> users(String query, Role role, int page) {
        String pattern = "%" + query.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return userQueries.search(pattern, role, pageRequest(page));
    }

    @Transactional
    public void setEnabled(Long id, boolean enabled, String actorEmail) {
        User user = users.findById(id)
                .orElseThrow(() -> new AdminRuleException("Không tìm thấy tài khoản."));
        if (!enabled && user.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new AdminRuleException("Bạn không thể khóa tài khoản đang đăng nhập.");
        }
        user.setEnabled(enabled);
    }

    @Transactional
    public void addSubject(String name) {
        String normalized = subjectName(name);
        if (subjectQueries.existsByNameIgnoreCase(normalized)) {
            throw new AdminRuleException("Tên môn học đã tồn tại.");
        }
        Subject subject = new Subject();
        subject.setName(normalized);
        subjects.save(subject);
    }

    @Transactional
    public void renameSubject(Long id, String name) {
        String normalized = subjectName(name);
        Subject subject = findSubject(id);
        if (subjectQueries.existsByNameIgnoreCaseAndIdNot(normalized, id)) {
            throw new AdminRuleException("Tên môn học đã tồn tại.");
        }
        subject.setName(normalized);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = findSubject(id);
        if (subjectQueries.isUsed(id)) {
            throw new AdminRuleException("Môn học đang được sử dụng.");
        }
        subjects.delete(subject);
    }

    public Page<BookingRequest> bookings(BookingStatus status, int page) {
        return bookingQueries.list(status, pageRequest(page));
    }

    private Subject findSubject(Long id) {
        return subjects.findById(id).orElseThrow(() -> new AdminRuleException("Không tìm thấy môn học."));
    }

    private String subjectName(String name) {
        return validatedText(name, 255, "Tên môn học phải có từ 1 đến 255 ký tự.");
    }

    private String validatedText(String text, int maxLength, String error) {
        String value = text == null ? "" : text.strip();
        if (value.isEmpty() || value.length() > maxLength) {
            throw new AdminRuleException(error);
        }
        return value;
    }

    private PageRequest pageRequest(int page) {
        return PageRequest.of(Math.max(0, page), PAGE_SIZE, NEWEST_FIRST);
    }

    public record Overview(long students, long tutors, long pendingTutors, Map<BookingStatus, Long> bookings) {
    }

    public record TutorReview(TutorProfile profile, List<TutorSubject> subjects, List<ProfileReview> history) {
    }
}
