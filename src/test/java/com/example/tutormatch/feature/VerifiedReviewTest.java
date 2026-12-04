package com.example.tutormatch.feature;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:reviews;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class VerifiedReviewTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    private final RequestPostProcessor student1 = user("student1@tutormatch.vn").roles("STUDENT");

    private BookingRequest yesterdaysTrial() {
        return bookings.findAll().stream()
                .filter(b -> b.getStudent().getEmail().equals("student1@tutormatch.vn")
                        && b.getAttendanceConfirmedAt() == null && b.getProposedStart() != null)
                .findFirst().orElseThrow();
    }

    private Long tutor1Id() {
        return profiles.findByUserId(users.findByEmail("tutor1@tutormatch.vn").orElseThrow().getId()).orElseThrow().getId();
    }

    @Test
    void disablingAStudentHidesTheirTrialReviewAndRecalculatesThePublicRating() throws Exception {
        var trial = yesterdaysTrial();
        String comment = "Nhận xét của học viên bị khóa";
        String base = "/student/requests/" + trial.getId();
        mvc.perform(post(base + "/attended").with(student1).with(csrf()));
        mvc.perform(post(base + "/review").with(student1).with(csrf()).param("rating", "1").param("comment", comment))
                .andExpect(flash().attribute("success", "Cảm ơn bạn đã đánh giá."));

        mvc.perform(post("/admin/users/" + trial.getStudent().getId() + "/enabled")
                        .with(user("admin@tutormatch.vn").roles("ADMIN")).with(csrf()).param("enabled", "false"))
                .andExpect(flash().attribute("success", "Đã khóa tài khoản."));

        Long tutorId = tutor1Id();
        mvc.perform(get("/tutors/" + tutorId))
                .andExpect(content().string(not(containsString(comment))))
                .andExpect(model().attribute("rating", new RatingService.Summary(5, 1)));
        mvc.perform(get("/tutors"))
                .andExpect(model().attribute("trialRatings", hasEntry(tutorId, new RatingService.Summary(5, 1))));
    }

    @Test
    void onlyAnAttendedTrialCanBeReviewedAndOnlyOnce() throws Exception {
        Long id = yesterdaysTrial().getId();
        String base = "/student/requests/" + id;

        mvc.perform(post(base + "/review").with(student1).with(csrf()).param("rating", "4"))
                .andExpect(flash().attribute("error", containsString("xác nhận đã học")));
        mvc.perform(post(base + "/attended").with(student1).with(csrf()));

        mvc.perform(post(base + "/review").with(student1).with(csrf()).param("rating", "6"))
                .andExpect(flash().attribute("error", containsString("1 đến 5 sao")));
        mvc.perform(post(base + "/review").with(student1).with(csrf()).param("rating", "4")
                        .param("comment", "Kiên nhẫn và chuẩn bị bài kỹ."))
                .andExpect(flash().attribute("success", "Cảm ơn bạn đã đánh giá."));
        mvc.perform(post(base + "/review").with(student1).with(csrf()).param("rating", "1"))
                .andExpect(flash().attribute("error", "Bạn đã đánh giá buổi học này."));
        assertThat(bookings.findById(id).orElseThrow().getRating()).isEqualTo(4);

        // The seeded 5-star review plus this 4-star review.
        mvc.perform(get("/tutors/" + tutor1Id()))
                .andExpect(content().string(containsString("Kiên nhẫn và chuẩn bị bài kỹ.")))
                .andExpect(content().string(containsString("(2 đánh giá)")))
                .andExpect(content().string(containsString("<b>4.5</b>")));
    }

    @Test
    void searchResultsShowSeededRatings() throws Exception {
        mvc.perform(get("/tutors").param("subjectId", subjects.findByName("Math").orElseThrow().getId().toString()))
                .andExpect(content().string(containsString("trên 5 sao")));
    }
}
