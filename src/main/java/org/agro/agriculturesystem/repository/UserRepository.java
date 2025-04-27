package org.agro.agriculturesystem.repository;

import org.agro.agriculturesystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
//for database operations
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    Optional<User> findByName(String name);

    // Check if a user with the given email exists
//    boolean existsByEmail(String email);
}