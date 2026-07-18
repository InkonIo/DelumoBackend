package com.lumo.delumo.service;

import com.lumo.delumo.dto.AdminDtos.*;
import com.lumo.delumo.entity.User;
import com.lumo.delumo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUser(UUID id) {
        return toResponse(findOrThrow(id));
    }

    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        User user = findOrThrow(id);

        if (request.email() != null) user.setEmail(request.email());
        if (request.role() != null) user.setRole(request.role());
        if (request.enabled() != null) user.setEnabled(request.enabled());

        userRepository.save(user);
        return toResponse(user);
    }

    public void deleteUser(UUID id) {
        User user = findOrThrow(id);
        userRepository.delete(user);
    }

    private User findOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.isEnabled(), u.getCreatedAt());
    }
}