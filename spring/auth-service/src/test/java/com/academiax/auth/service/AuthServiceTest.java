package com.academiax.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.academiax.auth.dto.AuthResponse;
import com.academiax.auth.dto.LoginRequest;
import com.academiax.auth.dto.RegisterRequest;
import com.academiax.auth.entity.UserAccount;
import com.academiax.auth.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class AuthServiceTest {
    private final Map<String, UserAccount> accounts = new HashMap<>();
    private AuthService authService;

    @BeforeEach
    void setUp() {
        UserRepository users = inMemoryUserRepository();
        PasswordEncoder passwordEncoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "encoded:" + rawPassword;
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return encode(rawPassword).equals(encodedPassword);
            }
        };
        authService = new AuthService(users, passwordEncoder,
                new JwtService("unit-test-signing-secret-that-is-long-enough"));
    }

    @Test
    void registerStoresTheChosenInstructorRoleAndNormalizedEmail() {
        AuthResponse response = authService.register(new RegisterRequest(
                "Taylor Teacher", "Teacher@Example.com", "Str0ng!Pass", "INSTRUCTOR"));

        UserAccount account = accounts.get("teacher@example.com");
        assertEquals("INSTRUCTOR", account.role());
        assertEquals("teacher@example.com", account.email());
        assertEquals("encoded:Str0ng!Pass", account.passwordHash());
        assertEquals("INSTRUCTOR", response.user().get("role"));
        assertEquals("teacher@example.com", response.user().get("email"));
    }

    @Test
    void registerStoresTheChosenStudentRole() {
        AuthResponse response = authService.register(new RegisterRequest(
                "Lee Learner", "learner@example.com", "Str0ng!Pass", "STUDENT"));

        assertEquals("STUDENT", response.user().get("role"));
    }

    @Test
    void publicRegistrationCannotCreateAnAdministrator() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () ->
                authService.register(new RegisterRequest(
                        "Platform Admin", "admin@example.com", "Str0ng!Pass", "ADMIN")));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals(0, accounts.size());
    }

    @Test
    void loginAcceptsCredentialsWhenTheSelectedRoleMatchesTheAccount() {
        authService.register(new RegisterRequest(
                "Taylor Teacher", "teacher@example.com", "Str0ng!Pass", "INSTRUCTOR"));

        AuthResponse response = authService.login(new LoginRequest(
                "Teacher@Example.com", "Str0ng!Pass"));

        assertEquals("INSTRUCTOR", response.user().get("role"));
        assertEquals("teacher@example.com", response.user().get("email"));
    }

    @Test
    void loginAutomaticallyReturnsTheStoredAccountRole() {
        authService.register(new RegisterRequest(
                "Lee Learner", "learner@example.com", "Str0ng!Pass", "STUDENT"));

        AuthResponse response = authService.login(new LoginRequest("learner@example.com", "Str0ng!Pass"));

        assertEquals("STUDENT", response.user().get("role"));
    }

    @Test
    void loginAutomaticallyReturnsTheProvisionedAdministratorRole() {
        authService.provision("admin@example.com", "Str0ng!Pass", "Platform Admin", "ADMIN");

        AuthResponse response = authService.login(new LoginRequest("admin@example.com", "Str0ng!Pass"));

        assertEquals("ADMIN", response.user().get("role"));
    }

    @Test
    void loginRejectsAnIncorrectPasswordForTheMatchingRole() {
        authService.register(new RegisterRequest(
                "Lee Learner", "learner@example.com", "Str0ng!Pass", "STUDENT"));

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () ->
                authService.login(new LoginRequest("learner@example.com", "wrong")));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    @Test
    void registrationRejectsDuplicateEmails() {
        authService.register(new RegisterRequest(
                "Lee Learner", "learner@example.com", "Str0ng!Pass", "STUDENT"));

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () ->
                authService.register(new RegisterRequest(
                        "Another Learner", "LEARNER@example.com", "Str0ng!Pass", "STUDENT")));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(1, accounts.size());
    }

    private UserRepository inMemoryUserRepository() {
        return (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[] {UserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByEmail" -> Optional.ofNullable(accounts.get((String) args[0]));
                    case "existsByEmail" -> accounts.containsKey((String) args[0]);
                    case "save" -> {
                        UserAccount account = (UserAccount) args[0];
                        accounts.put(account.email(), account);
                        yield account;
                    }
                    case "toString" -> "InMemoryUserRepository";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new UnsupportedOperationException("Unexpected repository call: " + method.getName());
                });
    }
}
