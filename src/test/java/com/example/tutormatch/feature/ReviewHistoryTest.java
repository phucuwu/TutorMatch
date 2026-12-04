package com.example.tutormatch.feature;

import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:reviewhistory;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class ReviewHistoryTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired SubjectRepository subjects;

    private final RequestPostProcessor admin = user("admin@tutormatch.vn").roles("ADMIN");
    private final RequestPostProcessor tutor5 = user("tutor5@tutormatch.vn").roles("TUTOR");

    @Test
    void rejectionFeedbackSurvivesResubmission() throws Exception {
        var account = users.findByEmail("tutor5@tutormatch.vn").orElseThrow();
        Long id = profiles.findByUserId(account.getId()).orElseThrow().getId();
        String reason = "Bổ sung kinh nghiệm dạy THCS.";

        mvc.perform(post("/admin/tutors/" + id + "/reject").with(admin).with(csrf()).param("reason", reason))
                .andExpect(flash().attribute("success", "Đã từ chối hồ sơ."));
        mvc.perform(get("/tutor/dashboard").with(tutor5)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Lý do từ chối · " + reason)));

        mvc.perform(multipart("/tutor/profile").with(tutor5).with(csrf())
                        .param("bio", "Đã cập nhật kinh nghiệm.").param("hourlyRate", "200000")
                        .param("teachingMode", "ONLINE")
                        .param("offerings[0].subjectId", subjects.findByName("Math").orElseThrow().getId().toString())
                        .param("offerings[0].level", "SECONDARY"))
                .andExpect(redirectedUrl("/tutor/dashboard"));

        mvc.perform(get("/tutor/dashboard").with(tutor5)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Lịch sử xét duyệt")))
                .andExpect(content().string(containsString(reason)))
                .andExpect(content().string(not(containsString("Quản trị viên"))));

        mvc.perform(post("/admin/tutors/" + id + "/approve").with(admin).with(csrf()))
                .andExpect(flash().attribute("success", "Đã duyệt hồ sơ."));
        mvc.perform(get("/admin/tutors/" + id).with(admin))
                .andExpect(content().string(stringContainsInOrder("Đã duyệt", "Quản trị viên", "Từ chối duyệt", reason)));
    }

    @Autowired com.example.tutormatch.config.ReviewHistoryBackfill backfill;
    @Autowired com.example.tutormatch.repository.ProfileReviewRepository reviews;

    @Test
    void backfillPreservesDecisionsRecordedBeforeHistoryExisted() throws Exception {
        var account = users.findByEmail("tutor5@tutormatch.vn").orElseThrow();
        var profile = profiles.findByUserId(account.getId()).orElseThrow();
        profile.setApprovalStatus(com.example.tutormatch.entity.ApprovalStatus.REJECTED);
        profile.setRejectionReason("Lý do trước khi nâng cấp");
        profile.setReviewedAt(java.time.LocalDateTime.of(2026, 1, 5, 9, 0));

        backfill.run(null);
        backfill.run(null);

        var history = reviews.findByTutorProfileIdOrderByDecidedAtDescIdDesc(profile.getId());
        org.assertj.core.api.Assertions.assertThat(history).hasSize(1);
        org.assertj.core.api.Assertions.assertThat(history.get(0).getReason()).isEqualTo("Lý do trước khi nâng cấp");
        org.assertj.core.api.Assertions.assertThat(history.get(0).getReviewer()).isNull();
    }

    @Test
    void historyIsNotShownToOtherTutors() throws Exception {
        var account = users.findByEmail("tutor5@tutormatch.vn").orElseThrow();
        Long id = profiles.findByUserId(account.getId()).orElseThrow().getId();
        mvc.perform(post("/admin/tutors/" + id + "/reject").with(admin).with(csrf()).param("reason", "Riêng tư"));
        mvc.perform(get("/tutor/dashboard").with(user("tutor1@tutormatch.vn").roles("TUTOR")))
                .andExpect(content().string(not(containsString("Riêng tư"))));
    }
}
