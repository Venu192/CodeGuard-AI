package com.codereview.agent.service;

import com.codereview.agent.dto.auth.AuthResponse;
import com.codereview.agent.dto.auth.LoginRequest;
import com.codereview.agent.dto.auth.RegisterRequest;
import com.codereview.agent.entity.User;
import com.codereview.agent.exception.BadRequestException;
import com.codereview.agent.repository.GithubAccountRepository;
import com.codereview.agent.repository.UserRepository;
import com.codereview.agent.security.JwtTokenProvider;
import com.codereview.agent.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private GithubAccountRepository githubAccountRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider jwtTokenProvider;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, githubAccountRepository, passwordEncoder, authenticationManager, jwtTokenProvider);
    }

    @Test
    void registerShouldCreateUserAndReturnJwt() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Alex Dev");
        req.setEmail("alex@example.com");
        req.setPassword("password123");

        when(userRepository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$12$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtTokenProvider.generateToken(any(UserPrincipal.class))).thenReturn("mock-jwt-token");
        when(jwtTokenProvider.getExpirationMs()).thenReturn(86400000L);
        when(githubAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());

        AuthResponse res = authService.register(req);
        assertEquals("mock-jwt-token", res.getAccessToken());
        assertEquals("alex@example.com", res.getUser().getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Alex Dev");
        req.setEmail("alex@example.com");
        req.setPassword("password123");

        when(userRepository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> authService.register(req));
    }

    @Test
    void loginShouldAuthenticateAndReturnToken() {
        User user = new User();
        user.setId(1L);
        user.setFullName("Alex Dev");
        user.setEmail("alex@example.com");
        user.setPasswordHash("$2a$12$hashed");
        user.setRole("USER");

        UserPrincipal principal = UserPrincipal.fromUser(user);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        LoginRequest req = new LoginRequest();
        req.setEmail("alex@example.com");
        req.setPassword("password123");

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken(principal)).thenReturn("jwt-login-token");
        when(jwtTokenProvider.getExpirationMs()).thenReturn(86400000L);
        when(githubAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());

        AuthResponse res = authService.login(req);
        assertEquals("jwt-login-token", res.getAccessToken());
    }
}
