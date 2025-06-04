package org.agro.agriculturesystem.repository;

import jakarta.transaction.Transactional;
import org.agro.agriculturesystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
//for database operations
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    long countByRole(String role);

//    @Modifying
//    @Transactional
//    @Query("UPDATE User u SET u.isActive = false WHERE u.id = :id")
//    void softDeleteById(@Param("id") int id);
}