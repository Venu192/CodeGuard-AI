package com.codereview.agent.service;

import com.codereview.agent.dto.auth.ChangePasswordRequest;
import com.codereview.agent.dto.auth.UpdateProfileRequest;
import com.codereview.agent.dto.auth.UserProfileDto;
import com.codereview.agent.entity.User;
import com.codereview.agent.exception.BadRequestException;
import com.codereview.agent.exception.ResourceNotFoundException;
import com.codereview.agent.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, AuthService authService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        return authService.getProfile(userId);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setFullName(request.getFullName().trim());
        user.setJobTitle(request.getJobTitle());
        user.setCompany(request.getCompany());
        User saved = userRepository.save(user);
        return authService.toProfileDto(saved);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
