package com.example.tutormatch.config;

import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.UserRepository;
import com.example.tutormatch.service.SubjectCatalog;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("railway")
@Order(0)
public class RailwayBootstrap implements ApplicationRunner {
    private final UserRepository users;
    private final SubjectCatalog subjects;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public RailwayBootstrap(UserRepository users, SubjectCatalog subjects, PasswordEncoder encoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password}") String password) {
        this.users = users;
        this.subjects = subjects;
        this.encoder = encoder;
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var existing = users.findByEmail(email);
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException("ADMIN_EMAIL is already in use by a non-admin account");
            }
            return;
        }

        if (password.isBlank() || password.length() < 16 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Set ADMIN_PASSWORD to at least 16 characters and at most 72 UTF-8 bytes");
        }

        subjects.ensureDefaultSubjects();
        User admin = new User();
        admin.setFullName("Quản trị viên");
        admin.setEmail(email);
        admin.setPasswordHash(encoder.encode(password));
        admin.setRole(Role.ADMIN);
        users.save(admin);
    }
}
