package com.academiax.auth.config;

import com.academiax.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }

    @Bean
    CommandLineRunner provisionDemoUsers(
            AuthService authService,
            @Value("${DEMO_INSTRUCTOR_EMAIL:}") String instructorEmail,
            @Value("${DEMO_INSTRUCTOR_PASSWORD:}") String instructorPassword,
            @Value("${DEMO_INSTRUCTOR_NAME:Demo Instructor}") String instructorName,
            @Value("${DEMO_ADMIN_EMAIL:}") String adminEmail,
            @Value("${DEMO_ADMIN_PASSWORD:}") String adminPassword,
            @Value("${DEMO_ADMIN_NAME:Demo Administrator}") String adminName) {
        return args -> {
            authService.provision(instructorEmail, instructorPassword, instructorName, "INSTRUCTOR");
            authService.provision(adminEmail, adminPassword, adminName, "ADMIN");
        };
    }
}
