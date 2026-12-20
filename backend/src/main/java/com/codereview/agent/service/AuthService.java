package com.codereview.agent.service;

import com.codereview.agent.dto.auth.*;
import com.codereview.agent.entity.GithubAccount;
import com.codereview.agent.entity.User;
import com.codereview.agent.exception.BadRequestException;
import com.codereview.agent.exception.ResourceNotFoundException;
import com.codereview.agent.exception.UnauthorizedException;
import com.codereview.agent.repository.GithubAccountRepository;
import com.codereview.agent.repository.UserRepository;
import com.codereview.agent.security.JwtTokenProvider;
import com.codereview.agent.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final GithubAccountRepository githubAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       GithubAccountRepository githubAccountRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.githubAccountRepository = githubAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setJobTitle(request.getJobTitle());
        user.setCompany(request.getCompany());
        user.setActive(true);

        User saved = userRepository.save(user);
        UserPrincipal principal = UserPrincipal.fromUser(saved);
        String token = jwtTokenProvider.generateToken(principal);
        return new AuthResponse(token, jwtTokenProvider.getExpirationMs(), toProfileDto(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
            .orElseThrow(() -> new UnauthorizedException("User account not found."));

        String token = jwtTokenProvider.generateToken(principal);
        return new AuthResponse(token, jwtTokenProvider.getExpirationMs(), toProfileDto(user));
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return toProfileDto(user);
    }

    public UserProfileDto toProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setJobTitle(user.getJobTitle());
        dto.setCompany(user.getCompany());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setCreatedAt(user.getCreatedAt());

        Optional<GithubAccount> ghOpt = githubAccountRepository.findByUserId(user.getId());
        dto.setGithubConnected(ghOpt.isPresent());
        ghOpt.ifPresent(gh -> dto.setGithubUsername(gh.getGithubUsername()));
        return dto;
    }
}
