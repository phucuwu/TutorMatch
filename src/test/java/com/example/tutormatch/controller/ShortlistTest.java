package com.example.tutormatch.controller;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.repository.TutorProfileQueries;
import com.example.tutormatch.repository.UserRepository;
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

    @Test
    void studentsCompareTheirOwnPublicTutorsAndCanRemoveThem() throws Exception {
        var student = user("student1@tutormatch.vn").roles("STUDENT");
        var other = user("student2@tutormatch.vn").roles("STUDENT");
        var tutor = user("tutor1@tutormatch.vn").roles("TUTOR");
        var first = profiles.findByUserId(users.findByEmail("tutor1@tutormatch.vn").orElseThrow().getId()).orElseThrow();
        var second = profiles.findByUserId(users.findByEmail("tutor2@tutormatch.vn").orElseThrow().getId()).orElseThrow();
        String list = "/student/saved";
        String save = list + "/" + first.getId();
        mvc.perform(post(save).with(tutor).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(save).with(student)).andExpect(status().isForbidden());
        for (var profile : java.util.List.of(first, second, first)) {
            mvc.perform(post(list + "/" + profile.getId()).with(student).with(csrf())).andExpect(redirectedUrl(list));
        }
        mvc.perform(get(list).with(student)).andExpect(status().isOk())
                .andExpect(model().attribute("tutors", aMapWithSize(2)))
                .andExpect(content().string(stringContainsInOrder(second.getUser().getFullName(), first.getUser().getFullName())));
        mvc.perform(post(save + "/remove").with(other).with(csrf())).andExpect(redirectedUrl(list));
        mvc.perform(get(list).with(other)).andExpect(model().attribute("tutors", aMapWithSize(0)));
        mvc.perform(get("/tutors/" + first.getId()).with(student))
                .andExpect(content().string(containsString("Xem danh sách đã lưu")));
        first.setApprovalStatus(ApprovalStatus.PENDING);
        mvc.perform(get(list).with(student)).andExpect(model().attribute("tutors", aMapWithSize(1)));
        mvc.perform(post(save).with(student).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post(list + "/" + second.getId() + "/remove").with(student).with(csrf())).andExpect(redirectedUrl(list));
        mvc.perform(get(list).with(student)).andExpect(model().attribute("tutors", aMapWithSize(0)));
    }
}
