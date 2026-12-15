package com.example.tutormatch.feature;

import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.service.AdminService;
import com.example.tutormatch.service.TutorProfileService;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:tutor_cv;MODE=MySQL"})
@AutoConfigureMockMvc
class TutorCvTest {
    private static final String OWNER = "tutor5@tutormatch.vn";
    @TempDir static Path uploads;
    @Autowired MockMvc mvc;
    @Autowired TutorProfileService profiles;
    @Autowired SubjectRepository subjects;
    @Autowired AdminService admin;

    @DynamicPropertySource
    static void storage(DynamicPropertyRegistry properties) {
        properties.add("app.upload.dir", uploads::toString);
    }

    private RequestBuilder save(String contents) {
        return multipart("/tutor/profile")
                .file(new MockMultipartFile("cv", "resume.pdf", "application/pdf", contents.getBytes(StandardCharsets.UTF_8)))
                .param("bio", "Math tutor").param("hourlyRate", "200000").param("teachingMode", "ONLINE")
                .param("offerings[0].subjectId", subjects.findByName("Math").orElseThrow().getId().toString())
                .param("offerings[0].level", "SECONDARY").with(user(OWNER).roles("TUTOR")).with(csrf());
    }

    @Test
    void tutorCanManagePendingCvAndPublishItAfterReview() throws Exception {
        var owner = user(OWNER).roles("TUTOR");
        var id = profiles.ownProfile(OWNER).getId();
        var url = "/tutors/" + id + "/cv";
        mvc.perform(get("/tutor/dashboard").with(owner))
                .andExpect(content().string(containsString("/tutor/profile#cv-upload")));
        mvc.perform(save("%PDF-first")).andExpect(redirectedUrl("/tutor/dashboard"));
        mvc.perform(get("/tutor/profile").with(owner))
                .andExpect(content().string(containsString("/tutor/profile/cv")));
        mvc.perform(get("/tutor/profile/cv").with(owner)).andExpect(content().string("%PDF-first"));
        mvc.perform(get("/tutor/profile/cv").with(user("tutor2@tutormatch.vn").roles("TUTOR")))
                .andExpect(status().isNotFound());
        mvc.perform(get(url)).andExpect(status().isNotFound());
        mvc.perform(save("invalid")).andExpect(model().hasErrors());
        mvc.perform(get("/tutor/profile/cv").with(owner)).andExpect(content().string("%PDF-first"));
        mvc.perform(save("%PDF-second")).andExpect(redirectedUrl("/tutor/dashboard"));
        mvc.perform(save("")).andExpect(redirectedUrl("/tutor/dashboard"));
        admin.approve(id, "admin@tutormatch.vn");
        mvc.perform(get("/tutors/" + id)).andExpect(content().string(containsString(url)));
        mvc.perform(get(url)).andExpect(content().contentType("application/pdf"))
                .andExpect(content().string("%PDF-second"));
    }
}
