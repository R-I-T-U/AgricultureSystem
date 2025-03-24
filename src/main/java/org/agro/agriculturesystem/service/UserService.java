package org.agro.agriculturesystem.service;

import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.agro.agriculturesystem.dto.UserDTO;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
            throw e; // Re-throw the exception to propagate it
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
            System.out.println("id is "+user.getId());

            logger.info("Login successful for user: {}", email);
            return user; // Return the authenticated user
        } catch (Exception e) {
            logger.error("Error during login: {}", e.getMessage(), e);
            throw e;
        }
    }
}
    
