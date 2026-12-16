package com.example.tutormatch.controller;

import com.example.tutormatch.repository.TutorSubjectQueries;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:legacysearch;MODE=MySQL"})
@AutoConfigureMockMvc
class LegacySearchTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Autowired TutorSubjectQueries offerings;

    @Test
    @org.springframework.transaction.annotation.Transactional
    void searchAndProfilesSkipRetiredOfferings() throws Exception {
        db.execute("alter table tutor_subject alter column level varchar(32) not null");
        db.update("""
                insert into tutor_subject (tutor_profile_id, subject_id, level)
                select distinct tutor_profile_id, subject_id, 'PRIMARY' from tutor_subject
                """);
        var student = user("student1@tutormatch.vn").roles("STUDENT");
        mvc.perform(get("/student/search").with(student)).andExpect(status().isOk())
                .andExpect(model().attribute("results", not(anEmptyMap())));
        mvc.perform(get("/tutors")).andExpect(status().isOk());
        Long id = db.queryForObject("select min(id) from tutor_profile where approval_status = 'APPROVED'", Long.class);
        mvc.perform(get("/tutors/{id}", id)).andExpect(status().isOk());
        db.queryForList("select id from tutor_profile", Long.class).forEach(offerings::deleteByTutorProfileId);
        org.junit.jupiter.api.Assertions.assertTrue(db.queryForObject(
                "select count(*) from tutor_subject where level = 'PRIMARY'", Integer.class) > 0);
        mvc.perform(get("/tutors")).andExpect(status().isOk())
                .andExpect(model().attribute("results", anEmptyMap()));
    }
}
