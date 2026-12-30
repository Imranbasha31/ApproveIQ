package com.imranbasha.approveiq.repository;

import com.imranbasha.approveiq.model.Role;
import com.imranbasha.approveiq.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);
}
