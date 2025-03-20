package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // Find user by email
    Optional<User> findByEmail(String email);

    // Check if a user with the given email exists
    boolean existsByEmail(String email);
}