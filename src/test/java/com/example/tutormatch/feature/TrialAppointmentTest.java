package com.example.tutormatch.feature;

import com.example.tutormatch.config.TimeConfig;
import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:trial;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class TrialAppointmentTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    private final RequestPostProcessor student1 = user("student1@tutormatch.vn").roles("STUDENT");
    private final RequestPostProcessor student2 = user("student2@tutormatch.vn").roles("STUDENT");
    private final RequestPostProcessor tutor1 = user("tutor1@tutormatch.vn").roles("TUTOR");
    private final LocalDate saturday = LocalDate.now(TimeConfig.ZONE).with(TemporalAdjusters.next(DayOfWeek.SATURDAY));

    private TutorProfile tutor() {
        var account = users.findByEmail("tutor1@tutormatch.vn").orElseThrow();
        return profiles.findByUserId(account.getId()).orElseThrow();
    }

    private ResultActions request(RequestPostProcessor student, LocalDate date, int hour) throws Exception {
        return mvc.perform(post("/student/requests").with(student).with(csrf())
                .param("tutorId", tutor().getId().toString())
                .param("offering", subjects.findByName("Math").orElseThrow().getId() + ":HIGH_SCHOOL")
                .param("proposedDate", date.toString()).param("proposedHour", String.valueOf(hour)));
    }

    private BookingRequest latest() {
        return bookings.findAll().stream().max(Comparator.comparing(BookingRequest::getId)).orElseThrow();
    }

    @Test
    void studentProposesAnExactHourInsideTheTutorsWeeklyHours() throws Exception {
        request(student1, saturday, 8).andExpect(redirectedUrl("/student/requests"));
        BookingRequest booking = latest();
        assertThat(booking.getProposedStart()).isEqualTo(LocalDateTime.of(saturday, java.time.LocalTime.of(8, 0)));
        assertThat(booking.getPreferredSchedule()).startsWith("Học thử lúc 08:00");

        mvc.perform(get("/tutor/dashboard").with(tutor1))
                .andExpect(content().string(containsString("Thứ Bảy, " + saturday.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " · 08:00 – 09:00")));
    }

    @Test
    void rejectsHoursOutsideWeeklyHoursAndPastDates() throws Exception {
        long before = bookings.count();
        request(student1, saturday, 15).andExpect(flash().attribute("error", containsString("giờ dạy hằng tuần")));
        request(student1, LocalDate.now(TimeConfig.ZONE).minusDays(1), 8)
                .andExpect(flash().attribute("error", containsString("60 ngày")));
        assertThat(bookings.count()).isEqualTo(before);
    }

    @Autowired com.example.tutormatch.repository.TutorAvailabilityRepository hours;

    @Test
    void acceptanceRechecksTheTutorsCurrentWeeklyHours() throws Exception {
        request(student1, saturday, 8);
        Long id = latest().getId();
        var saturdayMorning = hours.findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(tutor().getId()).stream()
                .filter(slot -> slot.getDayOfWeek() == DayOfWeek.SATURDAY).findFirst().orElseThrow();
        mvc.perform(post("/tutor/availability/" + saturdayMorning.getId() + "/delete").with(tutor1).with(csrf()));
        mvc.perform(post("/tutor/requests/" + id + "/accept").with(tutor1).with(csrf()))
                .andExpect(flash().attribute("error", containsString("không còn nằm trong giờ dạy")));
        assertThat(bookings.findById(id).orElseThrow().getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void tutorCannotAcceptTwoTrialsAtTheSameHour() throws Exception {
        request(student1, saturday, 8);
        Long first = latest().getId();
        request(student2, saturday, 8);
        Long second = latest().getId();

        mvc.perform(post("/tutor/requests/" + first + "/accept").with(tutor1).with(csrf()))
                .andExpect(flash().attribute("success", "Đã chấp nhận yêu cầu."));
        mvc.perform(post("/tutor/requests/" + second + "/accept").with(tutor1).with(csrf()))
                .andExpect(flash().attribute("error", "Bạn đã nhận một buổi học khác vào giờ này."));
        assertThat(bookings.findById(second).orElseThrow().getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @Test
    void studentsCannotRequestAnHourTheTutorHasAlreadyAccepted() throws Exception {
        request(student1, saturday, 8);
        mvc.perform(post("/tutor/requests/" + latest().getId() + "/accept").with(tutor1).with(csrf()));
        request(student2, saturday, 8).andExpect(flash().attribute("error", containsString("đã có buổi học vào giờ này")));
    }

    @Test
    void missingFormFieldsAreABadRequestNotAServerError() throws Exception {
        mvc.perform(post("/tutor/availability").with(tutor1).with(csrf()).param("dayOfWeek", "SUNDAY"))
                .andExpect(status().isBadRequest());
    }
}
