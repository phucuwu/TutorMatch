package com.example.tutormatch.feature;

import com.example.tutormatch.config.TimeConfig;
import com.example.tutormatch.entity.BookingRequest;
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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:attendance;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class AttendanceTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    private final RequestPostProcessor student1 = user("student1@tutormatch.vn").roles("STUDENT");
    private final RequestPostProcessor student2 = user("student2@tutormatch.vn").roles("STUDENT");

    /** DemoData seeds an accepted trial between student1 and tutor1 that ended yesterday. */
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
    void studentConfirmsAttendanceOnceAfterTheTrialEnds() throws Exception {
        Long id = yesterdaysTrial().getId();
        String attended = "/student/requests/" + id + "/attended";

        mvc.perform(get("/student/requests").with(student1)).andExpect(content().string(containsString("Xác nhận đã học")));
        mvc.perform(post(attended).with(student2).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(attended).with(student1).with(csrf()))
                .andExpect(flash().attribute("success", containsString("Đã xác nhận buổi học")));
        mvc.perform(post(attended).with(student1).with(csrf()))
                .andExpect(flash().attribute("error", "Bạn đã xác nhận buổi học này."));
        assertThat(bookings.findById(id).orElseThrow().getAttendanceConfirmedAt()).isNotNull();

        mvc.perform(get("/tutor/dashboard").with(user("tutor1@tutormatch.vn").roles("TUTOR")))
                .andExpect(content().string(containsString("Học viên đã xác nhận buổi học")));
    }

    @Test
    void futureTrialsCannotBeConfirmedYet() throws Exception {
        LocalDate saturday = LocalDate.now(TimeConfig.ZONE).with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        mvc.perform(post("/student/requests").with(student2).with(csrf()).param("tutorId", tutor1Id().toString())
                .param("offering", subjects.findByName("Math").orElseThrow().getId() + ":HIGH_SCHOOL")
                .param("proposedDate", saturday.toString()).param("proposedHour", "8"));
        Long id = bookings.findAll().stream().max(Comparator.comparing(BookingRequest::getId)).orElseThrow().getId();
        mvc.perform(post("/tutor/requests/" + id + "/accept").with(user("tutor1@tutormatch.vn").roles("TUTOR")).with(csrf()));
        mvc.perform(post("/student/requests/" + id + "/attended").with(student2).with(csrf()))
                .andExpect(flash().attribute("error", containsString("đã kết thúc")));
    }
}
