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

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:calendar;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class CalendarExportTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    private final RequestPostProcessor student1 = user("student1@tutormatch.vn").roles("STUDENT");
    private final RequestPostProcessor tutor1 = user("tutor1@tutormatch.vn").roles("TUTOR");
    private final LocalDate saturday = LocalDate.now(TimeConfig.ZONE).with(TemporalAdjusters.next(DayOfWeek.SATURDAY));

    private Long requestTrial() throws Exception {
        var account = users.findByEmail("tutor1@tutormatch.vn").orElseThrow();
        Long tutorId = profiles.findByUserId(account.getId()).orElseThrow().getId();
        mvc.perform(post("/student/requests").with(student1).with(csrf()).param("tutorId", tutorId.toString())
                .param("offering", subjects.findByName("Math").orElseThrow().getId() + ":HIGH_SCHOOL")
                .param("proposedDate", saturday.toString()).param("proposedHour", "9"));
        return bookings.findAll().stream().max(Comparator.comparing(BookingRequest::getId)).orElseThrow().getId();
    }

    @Test
    void participantsDownloadTheAcceptedTrialInUtc() throws Exception {
        Long id = requestTrial();
        String url = "/bookings/" + id + "/calendar.ics";
        mvc.perform(get(url).with(student1)).andExpect(status().isNotFound());

        mvc.perform(post("/tutor/requests/" + id + "/accept").with(tutor1).with(csrf()));
        // 09:00 in Vietnam (UTC+7) is 02:00 UTC.
        String start = saturday.format(DateTimeFormatter.BASIC_ISO_DATE) + "T020000Z";
        String end = saturday.format(DateTimeFormatter.BASIC_ISO_DATE) + "T030000Z";
        for (var participant : java.util.List.of(student1, tutor1)) {
            mvc.perform(get(url).with(participant)).andExpect(status().isOk())
                    .andExpect(header().string("Content-Type", startsWith("text/calendar")))
                    .andExpect(header().string("Content-Disposition", containsString("hoc-thu-" + id + ".ics")))
                    .andExpect(content().string(containsString("BEGIN:VEVENT\r\n")))
                    .andExpect(content().string(containsString("DTSTART:" + start)))
                    .andExpect(content().string(containsString("DTEND:" + end)))
                    .andExpect(content().string(containsString("UID:booking-" + id + "@tutormatch")))
                    .andExpect(content().string(containsString("SUMMARY:Học thử Toán học · Nguyễn Minh Anh")));
        }
        mvc.perform(get("/student/requests").with(student1)).andExpect(content().string(containsString(url)));
    }

    @Test
    void otherUsersCannotDownloadSomeoneElsesTrial() throws Exception {
        Long id = requestTrial();
        mvc.perform(post("/tutor/requests/" + id + "/accept").with(tutor1).with(csrf()));
        String url = "/bookings/" + id + "/calendar.ics";
        mvc.perform(get(url).with(user("student2@tutormatch.vn").roles("STUDENT"))).andExpect(status().isNotFound());
        mvc.perform(get(url).with(user("tutor2@tutormatch.vn").roles("TUTOR"))).andExpect(status().isNotFound());
        mvc.perform(get(url)).andExpect(status().is3xxRedirection());
    }
}
