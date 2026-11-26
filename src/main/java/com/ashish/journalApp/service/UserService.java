package com.ashish.journalApp.service;

import com.ashish.journalApp.dto.SignupRequest;
import com.ashish.journalApp.dto.UpdateUserRequest;
import com.ashish.journalApp.dto.UserResponse;
import com.ashish.journalApp.entity.User;
import com.ashish.journalApp.exception.BadRequestException;
import com.ashish.journalApp.exception.ConflictException;
import com.ashish.journalApp.exception.ResourceNotFoundException;
import com.ashish.journalApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse registerUser(SignupRequest request) {
        return createAccount(request, List.of("USER"));
    }

    public UserResponse createAdmin(SignupRequest request) {
        return createAccount(request, List.of("USER", "ADMIN"));
    }

    public UserResponse getUserProfile(String userName) {
        return UserResponse.from(findEntityByUserName(userName));
    }

    public UserResponse updateUser(String userName, UpdateUserRequest request) {
        User user = findEntityByUserName(userName);

        if (request.email() != null) {
            user.setEmail(normalizeOptionalText(request.email(), true));
        }

        if (request.password() != null) {
            if (request.password().isBlank()) {
                throw new BadRequestException("Password cannot be blank");
            }
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.city() != null) {
            user.setCity(normalizeOptionalText(request.city(), false));
        }

        if (request.sentimentAnalysis() != null) {
            user.setSentimentAnalysis(request.sentimentAnalysis());
        }

        user.setUpdatedAt(LocalDateTime.now());

        try {
            User saved = userRepository.save(user);
            return UserResponse.from(saved);
        } catch (DuplicateKeyException e) {
            throw new ConflictException("Email is already in use by another account");
        }
    }

    public void deleteUser(String userName) {
        User user = findEntityByUserName(userName);
        userRepository.delete(user);
        log.info("Deleted user account '{}'", user.getUserName());
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    private UserResponse createAccount(SignupRequest request, List<String> roles) {
        String normalizedUserName = request.userName().trim().toLowerCase();
        if (userRepository.existsByUserName(normalizedUserName)) {
            throw new ConflictException("Username '" + normalizedUserName + "' is already taken");
        }

        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .userName(normalizedUserName)
                .email(normalizeOptionalText(request.email(), true))
                .password(passwordEncoder.encode(request.password()))
                .city(normalizeOptionalText(request.city(), false))
                .sentimentAnalysis(Boolean.TRUE.equals(request.sentimentAnalysis()))
                .roles(roles)
                .createdAt(now)
                .updatedAt(now)
                .build();

        try {
            User saved = userRepository.save(user);
            log.info("Created account '{}' with roles {}", saved.getUserName(), saved.getRoles());
            return UserResponse.from(saved);
        } catch (DuplicateKeyException e) {
            throw new ConflictException("Username or email is already registered");
        }
    }

    private User findEntityByUserName(String userName) {
        String normalized = userName.trim().toLowerCase();
        return userRepository.findByUserName(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + normalized));
    }

    private String normalizeOptionalText(String value, boolean lowercase) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return lowercase ? trimmed.toLowerCase() : trimmed;
    }
}