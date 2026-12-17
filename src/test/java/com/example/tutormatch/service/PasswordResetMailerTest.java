package com.example.tutormatch.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PasswordResetMailerTest {
    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendsVietnameseEmailWithConfiguredBaseUrlAndEncodedToken() {
        var mailer = new PasswordResetMailer(mailSender, "https://tutormatch.vn/", "no-reply@tutormatch.vn");

        mailer.send("hocvien@example.com", "abc+123/xyz=456&x");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getFrom()).isEqualTo("no-reply@tutormatch.vn");
        assertThat(message.getTo()).containsExactly("hocvien@example.com");
        assertThat(message.getSubject()).contains("Đặt lại mật khẩu");
        assertThat(message.getText())
                .contains("Xin chào")
                .contains("đặt lại mật khẩu")
                .contains("https://tutormatch.vn/reset-password?token=abc%2B123%2Fxyz%3D456%26x")
                .doesNotContain("https://tutormatch.vn//reset-password");
    }

    @Test
    void supportsBaseUrlWithSubpathAndPort() {
        var mailer = new PasswordResetMailer(mailSender, "http://localhost:8080/tutormatch/", " ");

        mailer.send(" gia.su@example.com ", "tok_123");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getFrom()).isEqualTo("no-reply@tutormatch.vn");
        assertThat(message.getTo()).containsExactly("gia.su@example.com");
        assertThat(message.getText()).contains("http://localhost:8080/tutormatch/reset-password?token=tok_123");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "/reset-password",
            "javascript:alert(1)",
            "ftp://tutormatch.vn",
            "https://",
            "https://user:pass@tutormatch.vn",
            "https://tutormatch.vn?next=evil",
            "https://tutormatch.vn#frag"
    })
    void rejectsUntrustedOrMalformedBaseUrl(String badBaseUrl) {
        var mailer = new PasswordResetMailer(mailSender, badBaseUrl, "no-reply@tutormatch.vn");

        assertThatThrownBy(() -> mailer.send("user@example.com", "token-123"))
                .isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(mailSender);
    }

    @Test
    void rejectsBlankEmailOrToken() {
        var mailer = new PasswordResetMailer(mailSender, "https://tutormatch.vn", "no-reply@tutormatch.vn");

        assertThatThrownBy(() -> mailer.send(" ", "token-123"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> mailer.send("user@example.com", " "))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(mailSender);
    }

    @Test
    void skipsSendingWhenNoMailSenderOrHostIsConfigured() {
        var withoutBean = new PasswordResetMailer((JavaMailSender) null, "", "no-reply@tutormatch.vn");
        assertThatCode(() -> withoutBean.send("user@example.com", "token-123")).doesNotThrowAnyException();

        var blankHostSender = new JavaMailSenderImpl();
        blankHostSender.setHost(" ");
        var withBlankHost = new PasswordResetMailer(blankHostSender, "", "no-reply@tutormatch.vn");
        assertThatCode(() -> withBlankHost.send("user@example.com", "token-123")).doesNotThrowAnyException();
    }

    @Test
    void preservesSpringStartupWithoutSmtpConfiguration() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(MailSenderAutoConfiguration.class))
                .withUserConfiguration(PasswordResetMailer.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(PasswordResetMailer.class);
                    assertThat(context).doesNotHaveBean(JavaMailSender.class);
                    assertThatCode(() -> context.getBean(PasswordResetMailer.class)
                            .send("user@example.com", "token-123"))
                            .doesNotThrowAnyException();
                });
    }

    @Test
    void preservesSpringStartupWhenMailHostPropertyIsEmpty() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(MailSenderAutoConfiguration.class))
                .withUserConfiguration(PasswordResetMailer.class)
                .withPropertyValues("spring.mail.host=")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(PasswordResetMailer.class);
                    assertThatCode(() -> context.getBean(PasswordResetMailer.class)
                            .send("user@example.com", "token-123"))
                            .doesNotThrowAnyException();
                });
    }
}
