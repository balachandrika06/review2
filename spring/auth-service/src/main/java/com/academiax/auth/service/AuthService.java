package com.academiax.auth.service;

import com.academiax.auth.dto.AuthResponse;
import com.academiax.auth.dto.LoginRequest;
import com.academiax.auth.dto.RegisterRequest;
import com.academiax.auth.entity.UserAccount;
import com.academiax.auth.repository.UserRepository;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (!Set.of("STUDENT", "INSTRUCTOR").contains(request.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator accounts must be provisioned by the platform owner");
        }
        String email = request.email().toLowerCase();
        if (isObviousTypoDomain(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That email domain looks misspelled. Check the address and try again.");
        }
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        }
        UserAccount account = users.save(new UserAccount(
                UUID.randomUUID().toString(), request.name(), email, request.role(),
                passwordEncoder.encode(request.password())));
        return AuthResponse.from(jwtService.issue(account), account);
    }

    public AuthResponse login(LoginRequest request) {
        UserAccount account = users.findByEmail(request.email().toLowerCase())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.passwordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return AuthResponse.from(jwtService.issue(account), account);
    }

    public UserAccount currentUser(String email) {
        return users.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public void provision(String email, String password, String name, String role) {
        if (email != null && !email.isBlank() && password != null && !password.isBlank()) {
            users.findByEmail(email.toLowerCase()).orElseGet(() -> users.save(new UserAccount(
                    UUID.randomUUID().toString(), name, email.toLowerCase(), role, passwordEncoder.encode(password))));
        }
    }

    private boolean isObviousTypoDomain(String email) {
        String domain = email.substring(email.indexOf('@') + 1);
        return Set.of("gmai.com", "gmial.com", "gamil.com", "hotmial.com", "outlok.com").contains(domain);
    }
}
