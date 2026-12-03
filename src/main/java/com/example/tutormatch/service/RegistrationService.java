package com.example.tutormatch.service;
import com.example.tutormatch.dto.RegistrationForm;

import com.example.tutormatch.entity.Role;
import com.example.tutormatch.entity.User;
import com.example.tutormatch.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public RegistrationService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public void register(RegistrationForm form, Role role) {
        String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
        User user = new User();
        user.setEmail(email);
        user.setFullName(form.getFullName().strip());
        user.setPasswordHash(encoder.encode(form.getPassword()));
        user.setRole(role);
        users.saveAndFlush(user);
    }
}
