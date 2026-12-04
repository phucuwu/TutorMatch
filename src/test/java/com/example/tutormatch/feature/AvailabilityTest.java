package com.example.tutormatch.feature;

import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.repository.TutorAvailabilityRepository;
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
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:availability;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class AvailabilityTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;
    @Autowired TutorAvailabilityRepository slots;

    private final RequestPostProcessor tutor1 = user("tutor1@tutormatch.vn").roles("TUTOR");

    private TutorProfile profile(int number) {
        var account = users.findByEmail("tutor" + number + "@tutormatch.vn").orElseThrow();
        return profiles.findByUserId(account.getId()).orElseThrow();
    }

    @Test
    void tutorAddsHoursThatAppearOnThePublicProfile() throws Exception {
        long before = slots.findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(profile(1).getId()).size();
        mvc.perform(post("/tutor/availability").with(tutor1).with(csrf())
                        .param("dayOfWeek", "SUNDAY").param("startHour", "14").param("endHour", "16"))
                .andExpect(redirectedUrl("/tutor/dashboard#gio-day")).andExpect(flash().attribute("success", "Đã thêm giờ dạy."));
        assertThat(slots.findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(profile(1).getId())).hasSize((int) before + 1);
        mvc.perform(get("/tutors/" + profile(1).getId()))
                .andExpect(content().string(containsString("Chủ nhật")))
                .andExpect(content().string(containsString("14:00 – 16:00")));
    }

    @Test
    void rejectsOverlappingAndInvertedHours() throws Exception {
        mvc.perform(post("/tutor/availability").with(tutor1).with(csrf())
                        .param("dayOfWeek", "SATURDAY").param("startHour", "9").param("endHour", "11"))
                .andExpect(flash().attribute("error", containsString("trùng")));
        mvc.perform(post("/tutor/availability").with(tutor1).with(csrf())
                        .param("dayOfWeek", "SUNDAY").param("startHour", "16").param("endHour", "14"))
                .andExpect(flash().attribute("error", containsString("sau giờ bắt đầu")));
    }

    @Test
    void tutorsCannotDeleteAnotherTutorsHours() throws Exception {
        var other = slots.findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(profile(2).getId()).get(0);
        mvc.perform(post("/tutor/availability/" + other.getId() + "/delete").with(tutor1).with(csrf()))
                .andExpect(status().isNotFound());
        assertThat(slots.findById(other.getId())).isPresent();
        mvc.perform(post("/tutor/availability").with(user("student1@tutormatch.vn").roles("STUDENT")).with(csrf())
                        .param("dayOfWeek", "SUNDAY").param("startHour", "14").param("endHour", "16"))
                .andExpect(status().isForbidden());
    }
}
