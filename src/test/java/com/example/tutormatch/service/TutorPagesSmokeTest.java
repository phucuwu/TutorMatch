package com.example.tutormatch.service;
import com.example.tutormatch.repository.TutorProfileQueries;

import com.example.tutormatch.entity.*;
import com.example.tutormatch.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TutorPagesSmokeTest {
    @Test
    void homepageGuidesVisitorsToOnePublicSearch() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/tutors\"")))
                .andExpect(content().string(containsString("name=\"subjectId\" required")))
                .andExpect(content().string(containsString("name=\"level\" required")))
                .andExpect(content().string(containsString("href=\"/#mon-hoc\"")))
                .andExpect(content().string(containsString("aria-label=\"Tìm gia sư\"")))
                .andExpect(content().string(containsString("Khám phá môn học")))
                .andExpect(content().string(not(containsString("cho con"))))
                .andExpect(content().string(containsString("/register?role=TUTOR")));
    }

    @Test
    void homepageKeepsAccountAccessForSignedInStudents() throws Exception {
        User student = userAccount("student@example.test", Role.STUDENT);
        mvc.perform(get("/").with(user(student.getEmail()).roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tài khoản")))
                .andExpect(content().string(not(containsString("Đăng nhập</a>"))));
    }

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired SubjectRepository catalog;
    @Autowired BookingRequestRepository bookings;
    @Autowired TutorProfileQueries profiles;

    @Test
    void submitsTwoOfferingsAndExchangesEmailOnlyAfterAcceptance() throws Exception {
        User tutor = userAccount("tutor-smoke@example.test", Role.TUTOR);
        User student = userAccount("student-smoke@example.test", Role.STUDENT);
        Subject subject = new Subject();
        subject.setName("Smoke Subject");
        catalog.save(subject);

        var asTutor = user(tutor.getEmail()).roles("TUTOR");
        var asStudent = user(student.getEmail()).roles("STUDENT");

        mvc.perform(get("/tutor/profile").with(asTutor))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("offerings[0].subjectId")));
        mvc.perform(multipart("/tutor/profile").with(asTutor).with(csrf())
                        .param("bio", "Tutor bio")
                        .param("hourlyRate", "200000")
                        .param("teachingMode", "ONLINE")
                        .param("offerings[0].subjectId", subject.getId().toString())
                        .param("offerings[0].level", "SECONDARY")
                        .param("offerings[1].subjectId", subject.getId().toString())
                        .param("offerings[1].level", "HIGH_SCHOOL"))
                .andExpect(redirectedUrl("/tutor/dashboard"));

        TutorProfile profile = profiles.findByUserId(tutor.getId()).orElseThrow();
        mvc.perform(get("/tutors/{id}", profile.getId()).with(asStudent)).andExpect(status().isNotFound());
        profile.setApprovalStatus(ApprovalStatus.APPROVED);
        mvc.perform(get("/tutors/{id}", profile.getId()).with(asStudent))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(subject.getId() + ":HIGH_SCHOOL")));
        mvc.perform(post("/student/requests").with(asStudent).with(csrf())
                        .param("tutorId", profile.getId().toString())
                        .param("offering", subject.getId() + ":HIGH_SCHOOL")
                        .param("preferredSchedule", "Monday"))
                .andExpect(redirectedUrl("/student/requests"));

        mvc.perform(get("/student/requests").with(asStudent))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(tutor.getEmail()))));
        mvc.perform(get("/tutor/dashboard").with(asTutor))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(student.getEmail()))));

        Long bookingId = bookings.findAll().get(0).getId();
        mvc.perform(post("/tutor/requests/{id}/accept", bookingId).with(asTutor).with(csrf()))
                .andExpect(redirectedUrl("/tutor/dashboard"));
        mvc.perform(get("/student/requests").with(asStudent))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(tutor.getEmail())));
        mvc.perform(get("/tutor/dashboard").with(asTutor))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(student.getEmail())));
    }

    private User userAccount(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(role.name());
        user.setRole(role);
        user.setPasswordHash("unused");
        return users.save(user);
    }
}
