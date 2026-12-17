package com.example.tutormatch.controller;

import com.example.tutormatch.config.SecurityConfig;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.service.PasswordResetService;
import com.example.tutormatch.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class PasswordRecoveryWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean RegistrationService registration;
    @MockitoBean PasswordResetService passwordReset;
    @MockitoBean UserRepository users;

    @Test
    void loginPageShowsForgotPasswordLinkAndResetConfirmation() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/forgot-password")))
                .andExpect(content().string(containsString("Quên mật khẩu?")))
                .andExpect(content().string(not(containsString("Đã đặt lại mật khẩu."))));

        mvc.perform(get("/login").param("reset", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đã đặt lại mật khẩu. Bạn có thể đăng nhập ngay.")));
    }

    @Test
    void forgotPasswordRequiresCsrfAndRedirectsAfterValidEmail() throws Exception {
        mvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Quên mật khẩu")));

        mvc.perform(post("/forgot-password").param("email", "user@example.test"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/forgot-password").param("email", "user@example.test").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/forgot-password?sent"));

        verify(passwordReset).requestReset("user@example.test");

        mvc.perform(get("/forgot-password").param("sent", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nếu email tồn tại trong hệ thống, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.")));
    }

    @Test
    void forgotPasswordValidatesEmailLikeRegistration() throws Exception {
        mvc.perform(post("/forgot-password").param("email", "").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(containsString("Nhập email.")));

        mvc.perform(post("/forgot-password").param("email", "not-an-email").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(containsString("Email không hợp lệ.")));

        mvc.perform(post("/forgot-password").param("email", "a".repeat(245) + "@example.vn").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(containsString("Email tối đa 254 ký tự.")));

        verify(passwordReset, never()).requestReset(anyString());
    }

    @Test
    void resetPasswordRedirectsOnSuccessAndRenders200OnInvalidOrExpiredToken() throws Exception {
        mvc.perform(get("/reset-password").param("token", "token-123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đặt lại mật khẩu")))
                .andExpect(content().string(containsString("value=\"token-123\"")));

        mvc.perform(post("/reset-password")
                        .param("token", "token-123")
                        .param("password", "password123")
                        .param("confirmPassword", "password123"))
                .andExpect(status().isForbidden());

        when(passwordReset.resetPassword("token-123", "password123")).thenReturn(true);
        mvc.perform(post("/reset-password")
                        .param("token", "token-123")
                        .param("password", "password123")
                        .param("confirmPassword", "password123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?reset"));

        when(passwordReset.resetPassword("expired", "password123")).thenReturn(false);
        mvc.perform(post("/reset-password")
                        .param("token", "expired")
                        .param("password", "password123")
                        .param("confirmPassword", "password123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().hasErrors())
                .andExpect(content().string(containsString("Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.")));
    }

    @Test
    void resetPasswordValidatesTokenPasswordAndConfirmation() throws Exception {
        mvc.perform(post("/reset-password")
                        .param("token", "")
                        .param("password", "password123")
                        .param("confirmPassword", "password123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "token"))
                .andExpect(content().string(containsString("Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn.")));

        mvc.perform(post("/reset-password")
                        .param("token", "token-123")
                        .param("password", "short")
                        .param("confirmPassword", "short")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "password"))
                .andExpect(content().string(containsString("Mật khẩu phải có từ 8 đến 72 ký tự.")));

        String over72Bytes = "á".repeat(37);
        mvc.perform(post("/reset-password")
                        .param("token", "token-123")
                        .param("password", over72Bytes)
                        .param("confirmPassword", over72Bytes)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "password"))
                .andExpect(content().string(containsString("Mật khẩu tối đa 72 byte.")));

        mvc.perform(post("/reset-password")
                        .param("token", "token-123")
                        .param("password", "password123")
                        .param("confirmPassword", "different123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "confirmPassword"))
                .andExpect(content().string(containsString("Mật khẩu xác nhận không khớp.")));

        verify(passwordReset, never()).resetPassword(anyString(), anyString());
    }
}
