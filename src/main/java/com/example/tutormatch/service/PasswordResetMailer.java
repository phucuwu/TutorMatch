package com.example.tutormatch.service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;

@Service
public class PasswordResetMailer {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetMailer.class);
    private static final String DEFAULT_FROM = "no-reply@tutormatch.vn";

    private final JavaMailSender mailSender;
    private final String baseUrl;
    private final String fromAddress;
    private final MailgunDelivery mailgun;

    @Autowired
    public PasswordResetMailer(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            ObjectProvider<MailgunDelivery> mailgunProvider,
            @Value("${app.base-url:}") String baseUrl,
            @Value("${app.mail.from:" + DEFAULT_FROM + "}") String fromAddress) {
        this(mailSenderProvider.getIfAvailable(), baseUrl, fromAddress, mailgunProvider.getIfAvailable());
    }

    PasswordResetMailer(JavaMailSender mailSender, String baseUrl, String fromAddress) {
        this(mailSender, baseUrl, fromAddress, null);
    }

    PasswordResetMailer(JavaMailSender mailSender, String baseUrl, String fromAddress, MailgunDelivery mailgun) {
        this.mailgun = mailgun;
        this.mailSender = mailSender;
        this.baseUrl = baseUrl == null ? "" : baseUrl.strip();
        this.fromAddress = StringUtils.hasText(fromAddress) ? fromAddress.strip() : DEFAULT_FROM;
    }

    @Async
    public void send(String email, String token) {
        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("Email must not be blank");
        }
        if (!StringUtils.hasText(token)) {
            throw new IllegalArgumentException("Token must not be blank");
        }
        if (mailgun == null && !isSmtpConfigured(mailSender)) {
            log.warn("SMTP is not configured; skipping password reset email delivery.");
            return;
        }

        String resetUrl = buildResetUrl(token.strip());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(email.strip());
        message.setSubject("[TutorMatch] Đặt lại mật khẩu");
        message.setText("""
                Xin chào,

                TutorMatch vừa nhận được yêu cầu đặt lại mật khẩu cho tài khoản gắn với email này.
                Vui lòng mở liên kết dưới đây để tạo mật khẩu mới:

                %s

                Nếu bạn không yêu cầu đặt lại mật khẩu, bạn có thể bỏ qua email này. Mật khẩu hiện tại của bạn sẽ không thay đổi.

                Trân trọng,
                TutorMatch
                """.formatted(resetUrl));

        try {
            if (mailgun != null) {
                mailgun.send(message);
            } else {
                mailSender.send(message);
            }
        } catch (MailException | RestClientException ex) {
            log.warn("Password reset delivery failed ({})", ex.getClass().getSimpleName());
        }
    }

    private String buildResetUrl(String token) {
        String normalizedBase = validateAndNormalizeBaseUrl(baseUrl);
        String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
        return normalizedBase + "/reset-password?token=" + encodedToken;
    }

    private static String validateAndNormalizeBaseUrl(String rawBaseUrl) {
        if (!StringUtils.hasText(rawBaseUrl)) {
            throw new IllegalStateException("app.base-url must be configured before sending password reset emails");
        }
        String trimmed = rawBaseUrl.strip();
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("app.base-url is not a valid URI", ex);
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if ((!"http".equals(scheme) && !"https".equals(scheme))
                || !StringUtils.hasText(uri.getHost())
                || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null) {
            throw new IllegalStateException(
                    "app.base-url must be an http(s) origin without credentials, query, or fragment");
        }
        return trimmed.replaceAll("/+$", "");
    }

    private static boolean isSmtpConfigured(JavaMailSender sender) {
        if (sender == null) {
            return false;
        }
        if (sender instanceof JavaMailSenderImpl impl) {
            return StringUtils.hasText(impl.getHost());
        }
        return true;
    }
}
