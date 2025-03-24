package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.UserDTO;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
//    to expose a registration API.

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") UserDTO userDTO) {
        try {
            userService.registerUser(userDTO);
            return "redirect:/register?success";
        } catch (Exception e) {
            return "redirect:/register?error=" + e.getMessage();
        }
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String email, @RequestParam String password, HttpSession session) {
        try {
            userService.loginUser(email, password, session);
            return "index";
        } catch (Exception e) {
            return "redirect:/login?error=" + e.getMessage();
        }
    }


}