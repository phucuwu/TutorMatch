package com.example.tutormatch.feature;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:report;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class TutorReportTest {
    @Autowired MockMvc mvc;

    @Test
    void adminSeesPerTutorPerformanceAndDownloadsCsv() throws Exception {
        var admin = user("admin@tutormatch.vn").roles("ADMIN");
        mvc.perform(get("/admin/reports").with(admin)).andExpect(status().isOk())
                .andExpect(model().attribute("rows", hasSize(12)))
                .andExpect(content().string(stringContainsInOrder("Nguyễn Minh Anh", "100%", "5.0")));
        mvc.perform(get("/admin/reports/tutors.csv").with(admin)).andExpect(status().isOk())
                .andExpect(header().string("Content-Type", startsWith("text/csv")))
                .andExpect(header().string("Content-Disposition", containsString("bao-cao-gia-su.csv")))
                .andExpect(content().string(startsWith("﻿Gia sư,Email")))
                .andExpect(content().string(containsString("\"Nguyễn Minh Anh\",\"tutor1@tutormatch.vn\",\"Đã duyệt\",2,2,0,100,1,5.0,1\r\n")));
    }

    @Test
    void reportsAreAdminOnly() throws Exception {
        mvc.perform(get("/admin/reports/tutors.csv").with(user("tutor1@tutormatch.vn").roles("TUTOR")))
                .andExpect(status().isForbidden());
    }
}
