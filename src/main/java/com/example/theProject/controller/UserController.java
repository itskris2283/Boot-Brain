package com.example.theProject.controller;

import com.example.theProject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // Show the registration page
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    // Show the login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // Handle registration form submission
    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role,
            Model model) {
        try {
            userService.registerUser(username, password, role);
            return "redirect:/login?registered"; // Redirect to login page after successful registration
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}