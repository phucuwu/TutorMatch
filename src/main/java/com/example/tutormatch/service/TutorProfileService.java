package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorSubjectQueries;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.dto.TutorProfileForm;
import com.example.tutormatch.repository.TutorAccountQueries;
import com.example.tutormatch.repository.ProfileReviewRepository;
import com.example.tutormatch.entity.ProfileReview;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.TutorSubject;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.TutorProfileRepository;
import com.example.tutormatch.repository.TutorSubjectRepository;
import com.example.tutormatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TutorProfileService {
    private final TutorProfileRepository profiles;
    private final TutorSubjectRepository subjects;
    private final TutorProfileQueries profileQueries;
    private final TutorSubjectQueries subjectQueries;
    private final TutorAccountQueries accounts;
    private final UserRepository users;
    private final SubjectCatalog catalog;
    private final CvStorage cvStorage;
    private final ProfileReviewRepository reviews;

    public TutorProfileService(TutorProfileRepository profiles, TutorSubjectRepository subjects,
                               TutorProfileQueries profileQueries, TutorSubjectQueries subjectQueries,
                               TutorAccountQueries accounts, UserRepository users, SubjectCatalog catalog,
                               CvStorage cvStorage, ProfileReviewRepository reviews) {
        this.reviews = reviews;
        this.profiles = profiles;
        this.subjects = subjects;
        this.profileQueries = profileQueries;
        this.subjectQueries = subjectQueries;
        this.accounts = accounts;
        this.users = users;
        this.catalog = catalog;
        this.cvStorage = cvStorage;
    }

    public TutorProfile ownProfile(String email) {
        User user = users.findByEmail(email).orElseThrow(TutorProfileService::forbidden);
        requireTutor(user);
        return profileQueries.findByUserId(user.getId()).orElse(null);
    }

    public TutorProfile viewProfile(Long id, boolean administrator) {
        return (administrator ? profileQueries.findWithUserById(id) : profileQueries.findPublicById(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<TutorSubject> offerings(Long profileId) {
        return subjectQueries.findByTutorProfileIdOrderBySubjectNameAscLevelAsc(profileId);
    }

    /** Pauses or resumes new booking requests without changing approval status. */
    @Transactional
    public void setAcceptingRequests(String email, boolean accepting) {
        User user = accounts.lockByEmail(email).orElseThrow(TutorProfileService::forbidden);
        requireTutor(user);
        TutorProfile profile = profileQueries.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Hãy tạo hồ sơ trước."));
        if (accepting) {
            profile.setRequestsPausedAt(null);
        } else if (profile.getRequestsPausedAt() == null) {
            profile.setRequestsPausedAt(java.time.LocalDateTime.now(com.example.tutormatch.config.TimeConfig.ZONE));
        }
    }

    /** Every admin decision on the signed-in tutor's own profile, newest first. */
    public List<ProfileReview> ownReviewHistory(String email) {
        TutorProfile profile = ownProfile(email);
        return profile == null ? List.of() : reviews.findByTutorProfileIdOrderByDecidedAtDescIdDesc(profile.getId());
    }

    public List<Subject> catalog() {
        return catalog.all();
    }

    @Transactional
    public void save(String email, TutorProfileForm form, MultipartFile cv) {
        User user = accounts.lockByEmail(email).orElseThrow(TutorProfileService::forbidden);
        requireTutor(user);
        String district = clean(form.getDistrict());
        if (form.getTeachingMode() != TeachingMode.ONLINE && district.isEmpty()) {
            throw new IllegalArgumentException("Hãy chọn quận/huyện nếu dạy trực tiếp.");
        }
        if (!district.isEmpty() && !HanoiDistricts.contains(district)) {
            throw new IllegalArgumentException("Hãy chọn một quận/huyện tại Hà Nội.");
        }
        List<TutorSubject> selected = selectedOfferings(form.getOfferings());
        // Admin reviews lock the same profile row before changing its approval status.
        TutorProfile profile = profileQueries.findByUserIdForUpdate(user.getId()).orElseGet(TutorProfile::new);
        profile.setUser(user);
        profile.setBio(form.getBio().strip());
        profile.setEducation(clean(form.getEducation()));
        profile.setExperience(clean(form.getExperience()));
        profile.setYearsExperience(form.getYearsExperience());
        profile.setHourlyRate(form.getHourlyRate());
        profile.setTeachingMode(form.getTeachingMode());
        profile.setDistrict(district);
        profile.setApprovalStatus(ApprovalStatus.PENDING);
        profile.setRejectionReason(null);
        profile.setReviewedAt(null);

        if (cv != null && !cv.isEmpty()) {
            replaceCv(profile, cv);
        }
        profiles.save(profile);
        subjectQueries.deleteByTutorProfileId(profile.getId());
        subjects.flush();
        selected.forEach(offering -> offering.setTutorProfile(profile));
        subjects.saveAll(selected);
    }

    private List<TutorSubject> selectedOfferings(List<TutorProfileForm.OfferingRow> rows) {
        Map<Long, Subject> available = catalog().stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));
        Set<SubjectLevel> seen = new HashSet<>();
        return rows.stream().map(row -> {
            Subject subject = available.get(row.getSubjectId());
            if (subject == null) {
                throw new IllegalArgumentException("Hãy chọn môn học có trong danh sách.");
            }
            if (!seen.add(new SubjectLevel(row.getSubjectId(), row.getLevel()))) {
                throw new IllegalArgumentException("Mỗi cặp môn học và cấp học chỉ xuất hiện một lần.");
            }
            TutorSubject offering = new TutorSubject();
            offering.setSubject(subject);
            offering.setLevel(row.getLevel());
            return offering;
        }).toList();
    }

    private record SubjectLevel(Long subjectId, Level level) {
    }

    private void replaceCv(TutorProfile profile, MultipartFile cv) {
        String oldFile = profile.getCvFilePath();
        String newFile = cvStorage.store(cv);
        profile.setCvFilePath(newFile);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    cvStorage.delete(oldFile);
                } else if (status == STATUS_ROLLED_BACK) {
                    cvStorage.delete(newFile);
                }
            }
        });
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static void requireTutor(User user) {
        if (user.getRole() != Role.TUTOR || !user.isEnabled()) {
            throw forbidden();
        }
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
}
