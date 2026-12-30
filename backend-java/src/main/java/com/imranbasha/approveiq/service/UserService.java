package com.imranbasha.approveiq.service;

import com.imranbasha.approveiq.dto.Dtos.CreateUserRequest;
import com.imranbasha.approveiq.dto.Dtos.UserResponse;
import com.imranbasha.approveiq.exception.ApiException;
import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.model.User;
import com.imranbasha.approveiq.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(CreateUserRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(existing -> {
            throw ApiException.conflict("A user with email " + request.email() + " already exists.");
        });
        User user = new User(request.name(), request.email(), request.department(), request.role());
        return UserResponse.from(userRepository.save(user));
    }

    public List<UserResponse> listUsers(Role role) {
        List<User> users = (role == null) ? userRepository.findAll() : userRepository.findByRole(role);
        return users.stream().map(UserResponse::from).toList();
    }

    public UserResponse getUser(String id) {
        return UserResponse.from(requireUser(id));
    }

    public void deleteUser(String id) {
        userRepository.delete(requireUser(id));
    }

    public User requireUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found: " + id));
    }
}
