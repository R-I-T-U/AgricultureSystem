package org.agro.agriculturesystem.service;

import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.agro.agriculturesystem.dto.UserDTO;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.util.Optional;

//handle business logic.
@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(UserDTO userDTO) {
        try {

            if (userRepository.findByEmail(userDTO.getEmail()).isPresent()) {
                logger.error("Email is already in use: {}", userDTO.getEmail());
                throw new RuntimeException("Email is already in use!");
            }

            User user = new User();
            user.setName(userDTO.getName());
            user.setEmail(userDTO.getEmail());
            user.setPassword(passwordEncoder.encode(userDTO.getPassword())); // Hash password
            user.setRole(userDTO.getRole());
            user.setJoinedDate(LocalDate.now());

            User savedUser = userRepository.save(user);
            return savedUser;
        } catch (Exception e) {
            logger.error("Error registering user: {}", e.getMessage(), e);
            throw e;
        }
    }

    public User loginUser(String email, String password, HttpSession session) {
        try {
            logger.info("Attempting login for user: {}", email);

            Optional<User> userOptional = userRepository.findByEmail(email);
            if (userOptional.isEmpty()) {
                logger.error("User not found with email: {}", email);
                throw new RuntimeException("User not found!");
            }

            User user = userOptional.get();

            if (!passwordEncoder.matches(password, user.getPassword())) {
                logger.error("Invalid password for user: {}", email);
                throw new RuntimeException("Invalid password!");
            }
            session.setAttribute("userId", user.getId());
            System.out.println("id is " + user.getId());

            logger.info("Login successful for user: {}", email);
            return user;
        } catch (Exception e) {
            logger.error("Error during login: {}", e.getMessage(), e);
            throw e;
        }
    }

    public User loginAdmin(String email, String password, HttpSession session) throws AccessDeniedException {
        try {
            logger.info("Attempting admin login for: {}", email);

            // 1. Find user by email
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> {
                        logger.error("Admin not found with email: {}", email);
                        return new UsernameNotFoundException("Invalid credentials");
                    });

            //  FIRST CHECK ROLE BEFORE PASSWORD
            if (!"ADMIN".equals(user.getRole())) {
                logger.warn("Unauthorized access attempt by non-admin user: {}", email);
                throw new AccessDeniedException("Administrator access only");
            }

            // 2. Verify password
            if (!passwordEncoder.matches(password, user.getPassword())) {
                logger.error("Invalid password attempt for admin: {}", email);
                throw new BadCredentialsException("Invalid credentials");
            }

            // 3. Set session attributes
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("role", user.getRole());
            session.setMaxInactiveInterval(30 * 60);

            logger.info("Admin login successful for: {} (ID: {})", email, user.getId());
            return user;

        } catch (Exception e) {
            logger.error("Admin login failed for {}: {}", email, e.getMessage());
            throw e;
        }
    }

}

    
