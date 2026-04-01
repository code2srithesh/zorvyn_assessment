package com.zorvyn.ledgercore.service;

import com.zorvyn.ledgercore.dto.request.UserCreateRequest;
import com.zorvyn.ledgercore.dto.response.UserResponse;
import com.zorvyn.ledgercore.entity.Role;
import com.zorvyn.ledgercore.entity.User;
import com.zorvyn.ledgercore.entity.UserStatus;
import com.zorvyn.ledgercore.exception.DuplicateResourceException;
import com.zorvyn.ledgercore.exception.ResourceNotFoundException;
import com.zorvyn.ledgercore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User with email " + request.getEmail() + " already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(UserStatus.ACTIVE)
                .build();

        return mapToResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        return mapToResponse(findById(id));
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, UserStatus status) {
        User user = findById(id);
        user.setStatus(status);
        return mapToResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUserRole(Long id, Role role) {
        User user = findById(id);
        user.setRole(role);
        return mapToResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findById(id);
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user); // Soft delete basically by status
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}