package com.example.tutormatch.feature;

import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.service.PasswordResetMailer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PasswordRecoveryTest {
    private static final String EMAIL = "student@example.test";
    private static final String OLD_PASSWORD = "OldPassword123!";
    private static final String NEW_PASSWORD = "NewPassword123!";

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @PersistenceContext EntityManager em;
    @MockitoBean PasswordResetMailer mailer;

    @Test
    void unknownEmailRedirectsWithoutSendingMail() throws Exception {
        mvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"email\"")));

        mvc.perform(post("/forgot-password")
                        .param("email", "unknown@example.test")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/forgot-password?sent"));

        mvc.perform(get("/forgot-password?sent"))
                .andExpect(status().isOk());

        verifyNoInteractions(mailer);
    }

    @Test
    void invalidTokenReturns200ErrorAndLeavesPasswordUnchanged() throws Exception {
        saveStudent(EMAIL, OLD_PASSWORD);

        mvc.perform(get("/reset-password")
                        .param("token", "invalid-token"))
                .andExpect(status().isOk());

        mvc.perform(post("/reset-password")
                        .param("token", "invalid-token")
                        .param("password", NEW_PASSWORD)
                        .param("confirmPassword", NEW_PASSWORD)
                        .with(csrf()))
                .andExpect(status().isOk());

        assertPasswordUnchanged();

        mvc.perform(post("/login")
                        .param("email", EMAIL)
                        .param("password", OLD_PASSWORD)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/search"));
    }

    @Test
    void invalidPasswordAndMismatchReturn200ErrorsWithoutConsumingToken() throws Exception {
        saveStudent(EMAIL, OLD_PASSWORD);
        String token = requestResetToken(EMAIL);

        mvc.perform(get("/reset-password")
                        .param("token", token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("name=\"confirmPassword\"")));

        mvc.perform(post("/reset-password")
                        .param("token", token)
                        .param("password", "")
                        .param("confirmPassword", "")
                        .with(csrf()))
                .andExpect(status().isOk());

        assertPasswordUnchanged();

        mvc.perform(post("/reset-password")
                        .param("token", token)
                        .param("password", "short")
                        .param("confirmPassword", "short")
                        .with(csrf()))
                .andExpect(status().isOk());

        assertPasswordUnchanged();

        mvc.perform(post("/reset-password")
                        .param("token", token)
                        .param("password", NEW_PASSWORD)
                        .param("confirmPassword", "DifferentPassword123!")
                        .with(csrf()))
                .andExpect(status().isOk());

        assertPasswordUnchanged();

        mvc.perform(post("/reset-password")
                        .param("token", token)
                        .param("password", NEW_PASSWORD)
                        .param("confirmPassword", NEW_PASSWORD)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?reset"));

        assertPasswordChangedTo(NEW_PASSWORD);
    }

    @Test
    void resetTokenIsSingleUseAndChangesLoginPassword() throws Exception {
        saveStudent(EMAIL, OLD_PASSWORD);
        var oldSession = (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("email", EMAIL).param("password", OLD_PASSWORD))
                .andExpect(redirectedUrl("/student/search"))
                .andReturn().getRequest().getSession();
        mvc.perform(get("/student/search").session(oldSession)).andExpect(status().isOk());

        String token = requestResetToken(EMAIL);

        mvc.perform(post("/reset-password")
                        .param("token", token)
                        .param("password", NEW_PASSWORD)
                        .param("confirmPassword", NEW_PASSWORD)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?reset"));

        mvc.perform(get("/student/search").session(oldSession))
                .andExpect(redirectedUrl("/login"));
        assertThat(oldSession.isInvalid()).isTrue();

        mvc.perform(get("/login?reset"))
                .andExpect(status().isOk());

        assertPasswordChangedTo(NEW_PASSWORD);

        mvc.perform(get("/reset-password")
                        .param("token", token))
                .andExpect(status().isOk());

        mvc.perform(post("/reset-password")
                        .param("token", token)
                        .param("password", "AnotherPassword123!")
                        .param("confirmPassword", "AnotherPassword123!")
                        .with(csrf()))
                .andExpect(status().isOk());

        assertPasswordChangedTo(NEW_PASSWORD);
    }

    private User saveStudent(String email, String rawPassword) {
        User user = new User();
        user.setFullName("Student Test");
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        User saved = users.saveAndFlush(user);
        em.clear();
        return saved;
    }

    private String requestResetToken(String email) throws Exception {
        mvc.perform(post("/forgot-password")
                        .param("email", email)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/forgot-password?sent"));

        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        verify(mailer).send(eq(email), tokenCaptor.capture());
        String token = tokenCaptor.getValue();
        assertThat(token).isNotBlank();
        return token;
    }

    private void assertPasswordUnchanged() {
        em.flush();
        em.clear();
        User reloaded = users.findByEmail(EMAIL).orElseThrow();
        assertThat(encoder.matches(OLD_PASSWORD, reloaded.getPasswordHash())).isTrue();
        assertThat(encoder.matches(NEW_PASSWORD, reloaded.getPasswordHash())).isFalse();
    }

    private void assertPasswordChangedTo(String expectedPassword) throws Exception {
        em.flush();
        em.clear();
        User reloaded = users.findByEmail(EMAIL).orElseThrow();
        assertThat(encoder.matches(expectedPassword, reloaded.getPasswordHash())).isTrue();
        assertThat(encoder.matches(OLD_PASSWORD, reloaded.getPasswordHash())).isFalse();

        mvc.perform(post("/login")
                        .param("email", EMAIL)
                        .param("password", OLD_PASSWORD)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        mvc.perform(post("/login")
                        .param("email", EMAIL)
                        .param("password", expectedPassword)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/search"));
    }
}
