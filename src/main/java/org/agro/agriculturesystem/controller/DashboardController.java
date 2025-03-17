package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/guides")
    public String guides(){
        return "guides";
    }

    @GetMapping("/machinery")
    public String farmMachinery(){
        return "farm-machinery";
    }

    @GetMapping("/weatherForecast")
    public String weatherForecast(){
        return "weather-forecast";
    }

    @GetMapping("/marketForecast")
    public String marketForecast(){
        return "market-forecast";
    }

    @GetMapping("/forum")
    public String forum(){
        return "forum";
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "login";
    }

    // for admin

    @GetMapping("/adminDashboard")
    public String adminDashboard(HttpSession session){
        if (session.getAttribute("userId") == null) {
            return "admin/login";
        }
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users() {
        return "admin/users";
    }

    @GetMapping("/content")
    public String content() {
        return "admin/content";
    }

    @GetMapping("adminGuides")
    public String adminGuides(){
        return "admin/guides";
    }

    @GetMapping("forums")
    public String forums(){
        return "admin/forums";
    }

    @GetMapping("marketData")
    public String marketData(){
        return "admin/market-data";
    }

    @GetMapping("adminMachinery")
    public String adminMachinery(){
        return "admin/machinery";
    }

    @GetMapping("settings")
    public String settings(){
        return "admin/settings";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        return "profile";
    }
}
