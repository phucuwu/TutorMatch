package com.example.tutormatch.service;

import com.example.tutormatch.entity.PasswordResetToken;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.PasswordResetTokenRepository;
import com.example.tutormatch.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Issues and consumes hashed, single-use, expiring password reset tokens with cooldown and latest-token enforcement.
 */
@Service
public class PasswordResetService {
    public static final Duration TOKEN_TTL = Duration.ofMinutes(30);
    public static final Duration REQUEST_COOLDOWN = Duration.ofMinutes(1);

    private static final int TOKEN_BYTES = 32;
    private static final int MAX_PASSWORD_BYTES = 72;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder TOKEN_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final HexFormat HEX = HexFormat.of();

    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetMailer mailer;
    private final Clock clock;

    public PasswordResetService(
            UserRepository users,
            PasswordResetTokenRepository tokens,
            PasswordEncoder passwordEncoder,
            PasswordResetMailer mailer,
            Clock clock) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.mailer = mailer;
        this.clock = clock;
    }

    /**
     * Issues a new password reset token for an active account when outside the resend cooldown.
     * Unknown, disabled, or rate-limited requests return silently without disclosing account state.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void requestReset(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        User user = tokens.lockUserByEmail(normalizedEmail).orElse(null);
        if (user == null || !user.isEnabled()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now(clock);
        if (tokens.existsByUserIdAndCreatedAtAfter(user.getId(), now.minus(REQUEST_COOLDOWN))) {
            return;
        }

        // Only the most recently issued token may remain usable.
        tokens.revokeActiveTokensForUser(user.getId(), now);

        String rawToken = generateRawToken();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setTokenHash(hashToken(rawToken));
        resetToken.setCreatedAt(now);
        resetToken.setExpiresAt(now.plus(TOKEN_TTL));
        tokens.saveAndFlush(resetToken);

        mailer.send(user.getEmail(), rawToken);
    }

    /**
     * Atomically consumes a valid, unexpired, unrevoked token and updates the account's password.
     * Returns {@code false} for any invalid, expired, superseded, or already-used token.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean resetPassword(String token, String password) {
        if (token == null || token.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            return false;
        }

        String tokenHash = hashToken(token);
        LocalDateTime now = LocalDateTime.now(clock);
        if (tokens.consumeIfActive(tokenHash, now) != 1) {
            return false;
        }

        PasswordResetToken resetToken = tokens.findWithUserByTokenHash(tokenHash).orElse(null);
        if (resetToken == null || !resetToken.getUser().isEnabled()) {
            return false;
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(password));
        users.save(user);
        return true;
    }

    private static String generateRawToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return TOKEN_ENCODER.encodeToString(bytes);
    }

    private static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HEX.formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
    }
}
