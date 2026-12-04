package com.example.tutormatch.feature;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.repository.BookingRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"app.seed.enabled=true", "spring.datasource.url=jdbc:h2:mem:recap;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class LessonRecapTest {
    @Autowired MockMvc mvc;
    @Autowired BookingRequestRepository bookings;

    private final RequestPostProcessor tutor1 = user("tutor1@tutormatch.vn").roles("TUTOR");

    private BookingRequest yesterdaysTrial() {
        return bookings.findAll().stream()
                .filter(b -> b.getStudent().getEmail().equals("student1@tutormatch.vn")
                        && b.getTutor().getUser().getEmail().equals("tutor1@tutormatch.vn"))
                .findFirst().orElseThrow();
    }

    @Test
    void tutorWritesARecapThatOnlyTheStudentSees() throws Exception {
        Long id = yesterdaysTrial().getId();
        mvc.perform(get("/tutor/dashboard").with(tutor1)).andExpect(content().string(containsString("Ghi tóm tắt buổi học")));
        mvc.perform(post("/tutor/requests/" + id + "/recap").with(tutor1).with(csrf())
                        .param("covered", "Ôn phương trình bậc hai").param("homework", "Làm bài 1–5 trang 42"))
                .andExpect(flash().attribute("success", "Đã lưu tóm tắt buổi học."));

        mvc.perform(get("/student/requests").with(user("student1@tutormatch.vn").roles("STUDENT")))
                .andExpect(content().string(containsString("Ôn phương trình bậc hai")))
                .andExpect(content().string(containsString("Làm bài 1–5 trang 42")));
        mvc.perform(get("/student/requests").with(user("student2@tutormatch.vn").roles("STUDENT")))
                .andExpect(content().string(not(containsString("Ôn phương trình bậc hai"))));
        mvc.perform(get("/tutors/" + yesterdaysTrial().getTutor().getId()))
                .andExpect(content().string(not(containsString("Ôn phương trình bậc hai"))));
    }

    @Test
    void otherTutorsCannotWriteARecapAndBlankRecapsAreRejected() throws Exception {
        Long id = yesterdaysTrial().getId();
        mvc.perform(post("/tutor/requests/" + id + "/recap").with(user("tutor2@tutormatch.vn").roles("TUTOR")).with(csrf())
                        .param("covered", "x"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tutor/requests/" + id + "/recap").with(tutor1).with(csrf()).param("covered", "   "))
                .andExpect(flash().attribute("error", containsString("Nhập nội dung đã học")));
    }
}
