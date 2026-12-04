package com.example.tutormatch.feature;

import com.example.tutormatch.dto.TutorProfileForm;
import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TeachingMode;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.service.AdminService;
import com.example.tutormatch.service.TutorProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:profile-resubmission;MODE=MySQL;LOCK_TIMEOUT=15000"
})
class ProfileResubmissionTest {
    @Autowired TutorProfileService tutorProfiles;
    @Autowired AdminService admin;
    @Autowired SubjectRepository subjects;
    @Autowired TutorProfileQueries profiles;
    @Autowired TransactionTemplate transactions;
    @Autowired JdbcTemplate jdbc;

    @Test
    void resubmissionDuringApprovalReturnsEditedProfileToPending() throws Exception {
        String tutorEmail = "tutor5@tutormatch.vn";
        Long profileId = tutorProfiles.ownProfile(tutorEmail).getId();
        var form = new TutorProfileForm();
        form.setBio("Updated profile after submission");
        form.setTeachingMode(TeachingMode.ONLINE);
        form.setHourlyRate(new BigDecimal("200000"));
        var offering = new TutorProfileForm.OfferingRow();
        offering.setSubjectId(subjects.findByName("Math").orElseThrow().getId());
        offering.setLevel(Level.SECONDARY);
        form.getOfferings().add(offering);

        var executor = Executors.newSingleThreadExecutor();
        try {
            var resubmission = transactions.execute(status -> {
                admin.approve(profileId, "admin@tutormatch.vn");
                var saving = executor.submit(() -> tutorProfiles.save(tutorEmail, form, null));
                // Hold the approval open until the resubmission reaches the locked row.
                awaitBlockedSession();
                return saving;
            });
            resubmission.get(10, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        var updated = tutorProfiles.ownProfile(tutorEmail);
        assertThat(updated.getBio()).isEqualTo(form.getBio());
        assertThat(updated.getApprovalStatus()).isEqualTo(ApprovalStatus.PENDING);
        assertThat(updated.getReviewedAt()).isNull();
        assertThat(profiles.findPublicById(profileId)).isEmpty();
    }

    private void awaitBlockedSession() {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        do {
            Integer blocked = jdbc.queryForObject(
                    "select count(*) from information_schema.sessions where blocker_id = session_id()",
                    Integer.class);
            if (blocked != null && blocked > 0) {
                return;
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Interrupted while waiting for the resubmission", interrupted);
            }
        } while (System.nanoTime() < deadline);
        throw new AssertionError("Resubmission did not reach the row locked by approval");
    }
}
