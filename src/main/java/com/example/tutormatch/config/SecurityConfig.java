package com.example.tutormatch.config;

import com.example.tutormatch.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import org.springframework.security.web.savedrequest.DefaultSavedRequest;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(account -> User.withUsername(account.getEmail())
                        .password(account.getPasswordHash())
                        .roles(account.getRole().name())
                        .disabled(!account.isEnabled())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository users) throws Exception {
        http.authorizeHttpRequests(rules -> rules
                        .requestMatchers("/", "/ready", "/login", "/register", "/register/**",
                                "/forgot-password", "/reset-password", "/css/**", "/js/**",
                                "/images/**", "/vendor/**", "/error", "/tutors", "/tutors/*", "/tutors/*/cv").permitAll()
                        .requestMatchers("/classes", "/classes/**").hasAnyRole("STUDENT", "TUTOR")
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/tutor", "/tutor/**").hasRole("TUTOR")
                        .requestMatchers("/student", "/student/**").hasRole("STUDENT")
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            String destination = authentication.getAuthorities().stream()
                                    .map(authority -> switch (authority.getAuthority()) {
                                        case "ROLE_ADMIN" -> "/admin";
                                        case "ROLE_TUTOR" -> "/tutor/dashboard";
                                        case "ROLE_STUDENT" -> "/student/search";
                                        default -> "/";
                                    })
                                    .findFirst()
                                    .orElse("/");
                            var cache = new HttpSessionRequestCache();
                            var saved = cache.getRequest(request, response);
                            if (destination.equals("/student/search") && saved instanceof DefaultSavedRequest target) {
                                String prefix = request.getContextPath();
                                String path = target.getRequestURI().substring(prefix.length());
                                if (path.matches("/student/book/[0-9]+")) {
                                    destination = path;
                                    String[] offerings = target.getParameterValues("offering");
                                    if (offerings != null && offerings.length == 1 && offerings[0].matches("[0-9]+:[A-Z_]+")) {
                                        destination += "?offering=" + offerings[0];
                                    }
                                }
                            }
                            cache.removeRequest(request, response);
                            response.sendRedirect(request.getContextPath() + destination);
                        })
                        .failureHandler((request, response, exception) -> response.sendRedirect(
                                request.getContextPath() + (exception instanceof DisabledException
                                        ? "/login?disabled" : "/login?error"))))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .addFilterBefore(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                                    FilterChain chain) throws ServletException, IOException {
                        var authentication = SecurityContextHolder.getContext().getAuthentication();
                        if (authentication != null && authentication.isAuthenticated()
                                && !(authentication instanceof AnonymousAuthenticationToken)
                                && users.findByEmail(authentication.getName()).filter(account -> account.isEnabled()).isEmpty()) {
                            new SecurityContextLogoutHandler().logout(request, response, authentication);
                            response.sendRedirect(request.getContextPath() + "/login?disabled");
                            return;
                        }
                        chain.doFilter(request, response);
                    }
                }, AuthorizationFilter.class);
        return http.build();
    }
}
