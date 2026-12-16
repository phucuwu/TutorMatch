package com.example.tutormatch.controller;

import java.math.BigDecimal;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.Subject;
import com.example.tutormatch.entity.TutorProfile;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.BookingRequestRepository;
import com.example.tutormatch.repository.SubjectRepository;
import com.example.tutormatch.repository.TutorProfileRepository;
import com.example.tutormatch.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AdminPagesTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired TutorProfileRepository tutors;
    @Autowired SubjectRepository subjects;
    @Autowired BookingRequestRepository bookings;

    @Test
    @WithMockUser(username = "admin@example.test", roles = "ADMIN")
    void rendersAdminPagesAndProtectsSubjectUsedByBooking() throws Exception {
        saveUser("Quản trị", "admin@example.test", Role.ADMIN);
        User student = saveUser("Mai Anh", "student@example.test", Role.STUDENT);
        TutorProfile tutor = new TutorProfile();
        tutor.setUser(saveUser("Minh Đức", "tutor@example.test", Role.TUTOR));
        tutor.setCvFilePath("cv.pdf");
        tutor.setHourlyRate(BigDecimal.valueOf(200000));
        tutors.save(tutor);
        Subject subject = new Subject();
        subject.setName("Địa lý");
        subjects.save(subject);
        BookingRequest booking = new BookingRequest();
        booking.setStudent(student);
        booking.setTutor(tutor);
        booking.setSubject(subject);
        booking.setLevel(Level.SECONDARY);
        booking.setPreferredSchedule("Chiều thứ Ba");
        bookings.save(booking);

        mvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chờ phản hồi")));
        mvc.perform(get("/admin/tutors"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/tutors/" + tutor.getId() + "/cv")));
        mvc.perform(get("/admin/tutors/{id}", tutor.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("200.000 đ/giờ")));
        mvc.perform(get("/admin/users").param("q", "@example.test").param("role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mai Anh")));
        mvc.perform(get("/admin/subjects"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Địa lý")));
        mvc.perform(get("/admin/bookings").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chiều thứ Ba")));
        mvc.perform(post("/admin/subjects/{id}/delete", subject.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Môn học đang được sử dụng."));
        assertThat(subjects.existsById(subject.getId())).isTrue();
    }

    private User saveUser(String fullName, String email, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);
        user.setPasswordHash("unused");
        return users.save(user);
    }
}
