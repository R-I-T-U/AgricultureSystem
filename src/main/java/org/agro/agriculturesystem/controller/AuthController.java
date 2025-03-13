package org.agro.agriculturesystem.controller;


import ch.qos.logback.core.model.Model;
import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.model.User;
import org.agro.agriculturesystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String registerUser(@RequestParam String name, @RequestParam String email, @RequestParam String password, Model model) {
        User user = new User(name, email, password);
        userService.saveUser(user);
        return "redirect:/login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String name, @RequestParam String email, @RequestParam String password, HttpSession session) {
        User user = userService.findUserByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("userId", user.getId());
            return "redirect:/profile";
        }
        return "redirect:/login?error";
    }
}
