package com.example.tutormatch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class GmailApiSenderTest {
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final GmailApiSender gmail = new GmailApiSender(builder.build(), "client", "secret", "test+refresh");

    @Test
    void gmailReplacesSmtpWhenConfigured() {
        new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(MailSenderAutoConfiguration.class))
                .withUserConfiguration(GmailApiSender.class, PasswordResetMailer.class)
                .withPropertyValues("spring.mail.host=localhost", "GMAIL_CLIENT_ID=id",
                        "GMAIL_CLIENT_SECRET=secret", "GMAIL_REFRESH_TOKEN=refresh")
                .run(context -> {
                    assertThat(context).hasSingleBean(MailSender.class);
                    assertThat(context.getBean(MailSender.class)).isInstanceOf(GmailApiSender.class);
                });
    }

    @Test
    void sendsUtf8ResetLinkWithRefreshedAccessToken() {
        server.expect(requestTo("https://oauth2.googleapis.com/token"))
                .andExpect(content().string("grant_type=refresh_token&client_id=client&client_secret=secret&refresh_token=test%2Brefresh"))
                .andRespond(withSuccess("{\"access_token\":\"access\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://gmail.googleapis.com/gmail/v1/users/me/messages/send"))
                .andExpect(header("Authorization", "Bearer access"))
                .andExpect(request -> {
                    var body = ((MockClientHttpRequest) request).getBodyAsBytes();
                    var raw = new ObjectMapper().readTree(body).get("raw").asText();
                    try {
                        var mime = new MimeMessage(Session.getInstance(new Properties()),
                                new ByteArrayInputStream(Base64.getUrlDecoder().decode(raw)));
                        assertThat(mime.getFrom()[0].toString()).isEqualTo("sender@example.org");
                        assertThat(mime.getAllRecipients()[0].toString()).isEqualTo("student@example.org");
                        assertThat(mime.getSubject()).contains("Đặt lại mật khẩu");
                        assertThat(mime.getContent().toString()).contains("Xin chào", "https://example.org/reset-password?token=a%2Bb");
                    } catch (jakarta.mail.MessagingException ex) {
                        throw new AssertionError(ex);
                    }
                }).andRespond(withSuccess());
        new PasswordResetMailer(gmail, "https://example.org", "sender@example.org")
                .send("student@example.org", "a+b");
        server.verify();
    }

    @Test
    void failedRefreshDoesNotExposeResponseOrSendMail() {
        server.expect(requestTo("https://oauth2.googleapis.com/token"))
                .andRespond(withBadRequest().body("sensitive details"));
        assertThatThrownBy(() -> gmail.send(new SimpleMailMessage()))
                .isInstanceOf(MailSendException.class).hasMessageNotContaining("sensitive details");
        server.verify();
    }
}
