package com.example.tutormatch.controller;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.entity.TutorProfile;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:shortlist;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class ShortlistTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileQueries profiles;

    private final RequestPostProcessor student = user("student1@tutormatch.vn").roles("STUDENT");
    private static final String LIST = "/student/saved";

    private TutorProfile tutor(int number) {
        var account = users.findByEmail("tutor" + number + "@tutormatch.vn").orElseThrow();
        return profiles.findByUserId(account.getId()).orElseThrow();
    }

    @Test
    void savingRequiresStudentLoginAndCsrfToken() throws Exception {
        String save = LIST + "/" + tutor(1).getId();
        mvc.perform(post(save).with(user("tutor1@tutormatch.vn").roles("TUTOR")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post(save).with(student)).andExpect(status().isForbidden());
    }

    @Test
    void studentsCompareTheirOwnTutorsByRate() throws Exception {
        var first = tutor(1);
        var second = tutor(2);
        var other = user("student2@tutormatch.vn").roles("STUDENT");
        for (var profile : java.util.List.of(first, second, first)) {
            mvc.perform(post(LIST + "/" + profile.getId()).with(student).with(csrf())
                    .param("offering", "1:HIGH_SCHOOL"))
                    .andExpect(redirectedUrl("/tutors/" + profile.getId() + "?offering=1%3AHIGH_SCHOOL"));
        }
        mvc.perform(post(LIST + "/" + first.getId() + "/remove").with(other).with(csrf()))
                .andExpect(redirectedUrl(LIST));
        mvc.perform(get(LIST).with(other)).andExpect(model().attribute("tutors", aMapWithSize(0)));
        mvc.perform(get(LIST).with(student)).andExpect(status().isOk())
                .andExpect(model().attribute("tutors", aMapWithSize(2)))
                .andExpect(content().string(stringContainsInOrder(second.getUser().getFullName(), first.getUser().getFullName())));
        mvc.perform(get("/tutors/" + first.getId()).with(student))
                .andExpect(content().string(containsString("Xem danh sách đã lưu")));
        mvc.perform(post(LIST + "/" + first.getId() + "/remove").with(student).with(csrf()))
                .andExpect(redirectedUrl(LIST));
        mvc.perform(get(LIST).with(student)).andExpect(model().attribute("tutors", aMapWithSize(1)));
    }

    @Test
    void estimatesFourWeeksAtTheSelectedHours() throws Exception {
        mvc.perform(post(LIST + "/" + tutor(1).getId()).with(student).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get(LIST).param("weeklyHours", "3").with(student))
                .andExpect(status().isOk()).andExpect(content().string(containsString("2.640.000 đ")));
        mvc.perform(get(LIST).param("weeklyHours", "0").with(student)).andExpect(status().isBadRequest());
    }

    @Test
    void savingFromResultsKeepsActiveFilters() throws Exception {
        var profile = tutor(1);
        mvc.perform(post(LIST + "/" + profile.getId() + "/from-search").with(student).with(csrf())
                        .param("level", "HIGH_SCHOOL").param("maxRate", "250000"))
                .andExpect(redirectedUrl("/student/search?level=HIGH_SCHOOL&maxRate=250000"));
        mvc.perform(get("/student/search").param("level", "HIGH_SCHOOL").param("maxRate", "250000").with(student))
                .andExpect(status().isOk()).andExpect(model().attribute("savedIds", hasItem(profile.getId())))
                .andExpect(content().string(containsString("Đã lưu · Xem danh sách")));
    }

    @Test
    void disablingAnApprovedTutorHidesTheProfileAndBlocksSavingAndBooking() throws Exception {
        var profile = tutor(1);
        var path = LIST + "/" + profile.getId();
        mvc.perform(post(path).with(student).with(csrf())).andExpect(status().is3xxRedirection());
        profile.getUser().setEnabled(false);

        mvc.perform(get(LIST).with(student)).andExpect(model().attribute("unavailable", 1L))
                .andExpect(model().attribute("tutors", aMapWithSize(0)));
        mvc.perform(get("/tutors/" + profile.getId()).with(student)).andExpect(status().isNotFound());
        mvc.perform(post(path).with(student).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post("/student/requests").with(student).with(csrf())
                    .param("tutorId", profile.getId().toString()).param("offering", "1:HIGH_SCHOOL")
                    .param("preferredSchedule", "Saturday")).andExpect(status().isNotFound());
    }

    @Test
    void clearingUnavailableTutorsPreservesPublicTutors() throws Exception {
        var first = tutor(1);
        var second = tutor(2);
        for (var profile : java.util.List.of(first, second)) {
            mvc.perform(post(LIST + "/" + profile.getId()).with(student).with(csrf()))
                    .andExpect(status().is3xxRedirection());
        }
        first.setApprovalStatus(ApprovalStatus.PENDING);
        mvc.perform(get(LIST).with(student)).andExpect(model().attribute("unavailable", 1L))
                .andExpect(content().string(not(containsString(first.getUser().getFullName()))));
        mvc.perform(post(LIST + "/" + first.getId()).with(student).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post(LIST + "/clear-unavailable").with(student).with(csrf())).andExpect(redirectedUrl(LIST));
        first.setApprovalStatus(ApprovalStatus.APPROVED);
        mvc.perform(get(LIST).with(student)).andExpect(model().attribute("tutors", aMapWithSize(1)))
                .andExpect(content().string(containsString(second.getUser().getFullName())));
    }
}
