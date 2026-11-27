
package com.example.taskmanager.service;

import com.example.taskmanager.dto.request.UpdateUserRequest;
import com.example.taskmanager.dto.response.UserResponse;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 1. Get all users
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    // 2. Get user by ID
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = findUserById(id);

        return mapToUserResponse(user);
    }

    // 3. Update user
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request) {

        User user = findUserById(id);

        String email = request.email()
                .trim()
                .toLowerCase();

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new IllegalArgumentException(
                    "Email is already registered by another user"
            );
        }

        user.setName(request.name().trim());
        user.setEmail(email);

        User updatedUser = userRepository.save(user);

        return mapToUserResponse(updatedUser);
    }

    // 4. Activate or deactivate user
    public UserResponse updateUserStatus(
            Long id,
            Boolean isActive) {

        User user = findUserById(id);

        user.setIsActive(isActive);

        User updatedUser = userRepository.save(user);

        return mapToUserResponse(updatedUser);
    }

    // 5. Delete user (soft delete)
    public void deleteUser(Long id) {

        User user = findUserById(id);

        user.setIsActive(false);

        userRepository.save(user);
    }

    // Find user by ID
    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }

    // Convert Entity to DTO
    private UserResponse mapToUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getIsActive(),
                user.getCreatedAt()
        );
    }
}
