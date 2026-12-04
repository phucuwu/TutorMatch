package com.example.tutormatch.feature;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.repository.BookingRequestRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:pause;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class PauseRequestsTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    private final RequestPostProcessor tutor1 = user("tutor1@tutormatch.vn").roles("TUTOR");
    private final RequestPostProcessor student2 = user("student2@tutormatch.vn").roles("STUDENT");

    private TutorProfile profile() {
        return profiles.findByUserId(users.findByEmail("tutor1@tutormatch.vn").orElseThrow().getId()).orElseThrow();
    }

    @Test
    void pausedTutorStaysVisibleButRefusesNewRequests() throws Exception {
        mvc.perform(post("/tutor/intake").with(tutor1).with(csrf()).param("accepting", "false"))
                .andExpect(flash().attribute("success", "Đã tạm ngừng nhận học viên mới."));
        TutorProfile profile = profile();
        assertThat(profile.isAcceptingRequests()).isFalse();
        assertThat(profile.getApprovalStatus()).isEqualTo(ApprovalStatus.APPROVED);

        mvc.perform(get("/tutors/" + profile.getId()).with(student2)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Gia sư đang tạm ngừng nhận học viên mới.")))
                .andExpect(content().string(not(containsString("Gửi yêu cầu học"))));
        mvc.perform(get("/tutors").param("subjectId", subjects.findByName("Math").orElseThrow().getId().toString()))
                .andExpect(content().string(containsString("Tạm ngừng nhận học viên")));

        long before = bookings.count();
        mvc.perform(post("/student/requests").with(student2).with(csrf()).param("tutorId", profile.getId().toString())
                        .param("offering", subjects.findByName("Math").orElseThrow().getId() + ":HIGH_SCHOOL")
                        .param("preferredSchedule", "Tối thứ Hai"))
                .andExpect(flash().attribute("error", "Gia sư đang tạm ngừng nhận học viên mới."));
        assertThat(bookings.count()).isEqualTo(before);

        mvc.perform(post("/tutor/intake").with(tutor1).with(csrf()).param("accepting", "true"));
        mvc.perform(post("/student/requests").with(student2).with(csrf()).param("tutorId", profile.getId().toString())
                        .param("offering", subjects.findByName("Math").orElseThrow().getId() + ":HIGH_SCHOOL")
                        .param("preferredSchedule", "Tối thứ Hai"))
                .andExpect(redirectedUrl("/student/requests"));
        assertThat(bookings.count()).isEqualTo(before + 1);
    }

    @Test
    void onlyTutorsCanPause() throws Exception {
        mvc.perform(post("/tutor/intake").with(student2).with(csrf()).param("accepting", "false"))
                .andExpect(status().isForbidden());
    }
}
