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

    // Show the login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // Show the signup page
    @GetMapping("/signup")
    public String showSignupPage() {
        return "signup";
    }

    // Handle signup form submission
    @PostMapping("/signup")
    public String signup(@RequestParam String username, @RequestParam String password, Model model) {
        try {
            userService.registerUser(username, password);
            return "redirect:/login"; // Redirect to the login page after successful signup
        } catch (Exception e) {
            model.addAttribute("error", "Username already exists");
            return "signup";
        }
    }
}