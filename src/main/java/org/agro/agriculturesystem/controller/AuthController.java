package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.UserDTO;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.repository.UserRepository;
import org.agro.agriculturesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AuthController {
//    to expose a registration API.

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") UserDTO userDTO) {
        try {
            userService.registerUser(userDTO);
            return "index";
        } catch (Exception e) {
            return "redirect:/register?error=" + e.getMessage();
        }
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String email, @RequestParam String password, HttpSession session) {
        try {
            if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                return "redirect:/login?error=Email and password are required!";
            }

            userService.loginUser(email, password, session);
            return "index";
        } catch (Exception e) {
            return "redirect:/login?error=" + e.getMessage();
        }
    }

    @PostMapping("/adminLogin")
    public String loginAdmin(@RequestParam String email, @RequestParam String password, HttpSession session) {
        try {
            userService.loginAdmin(email, password, session);
            return "redirect:/adminDashboard";
        } catch (Exception e) {
            return "redirect:/adminLogin?error=" + e.getMessage();
        }
    }

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/users")
    public String getAllUsers(Model model, HttpSession session) {
        if (session.getAttribute("userId") == null || session.getAttribute("role") == null) {
            return "admin/login";
        }
        List<User> users = userRepository.findAll();
        model.addAttribute("userList", users);
        return "admin/users";
    }

}