package com.carpool.carpool.service;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carpool.carpool.dto.auth.RegisterRequest;
import com.carpool.carpool.dto.user.ChangePasswordRequest;
import com.carpool.carpool.dto.user.ProfileResponse;
import com.carpool.carpool.dto.user.ProfileUpdateRequest;
import com.carpool.carpool.entity.User;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.DuplicateResourceException;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.UserRepository;

@Service
public class UserService {

    private static final DateTimeFormatter MEMBER_SINCE_FORMAT =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection: Spring passes in the objects this class needs.
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String phone = request.getPhone().trim();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("email", "This email is already registered");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("phone", "This phone number is already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword())); // never store plain text

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // Two people registering the same email at the same instant can slip past the
            // checks above; the database UNIQUE constraint is the final safety net.
            throw new DuplicateResourceException(null, "This email or phone number is already registered");
        }
    }

    @Transactional(readOnly = true)
    public ProfileResponse getUserProfile(Long userId) {
        User user = findUser(userId);
        String memberSince = user.getCreatedAt() != null
                ? user.getCreatedAt().format(MEMBER_SINCE_FORMAT)
                : "-";
        return new ProfileResponse(
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                memberSince,
                Boolean.TRUE.equals(user.getIsActive()));
    }

    @Transactional
    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = findUser(userId);
        String phone = request.getPhone().trim();

        if (userRepository.existsByPhoneAndUserIdNot(phone, userId)) {
            throw new DuplicateResourceException("phone", "This phone number is already registered");
        }

        // Only these two fields are ever copied from the form.
        user.setFullName(request.getFullName().trim());
        user.setPhone(phone);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("phone", "This phone number is already registered");
        }
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = findUser(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("currentPassword", "Current password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("newPassword",
                    "New password must be different from your current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}