package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    // User Registration Endpoint
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestParam String name,
                                             @RequestParam String email,
                                             @RequestParam String password) {
        User user = userService.registerUser(name, email, password);
        return ResponseEntity.ok(user);
    }

    // User Login Endpoint
//    @PostMapping("/login")
//    public ResponseEntity<User> loginUser(@RequestParam String email,
//                                          @RequestParam String password) {
//        User user = userService.authenticateUser(email, password);
//        return ResponseEntity.ok(user);
//    }
}