package com.example.tutormatch.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.MimeMailMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@ConditionalOnProperty(name = "GMAIL_REFRESH_TOKEN")
class GmailApiSender implements MailSender {
    private final RestClient http;
    private final LinkedMultiValueMap<String, String> grant = new LinkedMultiValueMap<>();

    @Autowired
    GmailApiSender(@Value("${GMAIL_CLIENT_ID}") String clientId,
                   @Value("${GMAIL_CLIENT_SECRET}") String secret,
                   @Value("${GMAIL_REFRESH_TOKEN}") String refreshToken) {
        this(createClient(), clientId, secret, refreshToken);
    }

    GmailApiSender(RestClient http, String clientId, String secret, String refreshToken) {
        this.http = http;
        grant.add("grant_type", "refresh_token");
        grant.add("client_id", clientId);
        grant.add("client_secret", secret);
        grant.add("refresh_token", refreshToken);
    }

    private static RestClient createClient() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        return RestClient.builder().requestFactory(factory).build();
    }

    private record Token(@JsonProperty("access_token") String accessToken) {}

    @Override
    public void send(SimpleMailMessage... messages) {
        try {
            Token token = http.post().uri("https://oauth2.googleapis.com/token")
                    .body(grant).retrieve().body(Token.class);
            if (token == null || token.accessToken() == null || token.accessToken().isBlank()) {
                throw new MailSendException("Google did not return an access token");
            }
            for (SimpleMailMessage message : messages) {
                http.post().uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
                        .headers(headers -> headers.setBearerAuth(token.accessToken()))
                        .body(Map.of("raw", encode(message))).retrieve().toBodilessEntity();
            }
        } catch (RestClientException | MessagingException | IOException ex) {
            // Response bodies and message contents can contain sensitive data.
            throw new MailSendException("Gmail delivery failed: " + ex.getClass().getSimpleName());
        }
    }

    private static String encode(SimpleMailMessage message) throws MessagingException, IOException {
        var mime = new MimeMessage(Session.getInstance(new Properties()));
        message.copyTo(new MimeMailMessage(new MimeMessageHelper(mime, "UTF-8")));
        var bytes = new ByteArrayOutputStream();
        mime.writeTo(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
    }
}
