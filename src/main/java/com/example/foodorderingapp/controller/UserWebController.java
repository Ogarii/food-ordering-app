package com.example.foodorderingapp.controller;

import com.example.foodorderingapp.DTO.UserDTO;
import com.example.foodorderingapp.model.User;
import com.example.foodorderingapp.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/user")
public class UserWebController {

    @Autowired
    private UserService userService;

    /**
     * Show Login Page
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "user-login";
    }

    /**
     * Show Signup Page
     */
    @GetMapping("/signup")
    public String showSignupPage() {
        return "user-signup";
    }

    /**
     * Process Login
     */
    @PostMapping("/login")
    public String processLogin(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        try {
            UserDTO.LoginRequest loginRequest = new UserDTO.LoginRequest(email, password);
            UserDTO.UserResponse userResponse = userService.login(loginRequest);

            // Store user info in session
            session.setAttribute("userId", userResponse.getId());
            session.setAttribute("userName", userResponse.getName());
            session.setAttribute("userEmail", userResponse.getEmail());

            return "redirect:/user/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "user-login";
        }
    }

    /**
     * Process Signup
     */
    @PostMapping("/signup")
    public String processSignup(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String password,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String address,
                                HttpSession session,
                                Model model) {
        try {
            UserDTO.SignupRequest signupRequest = new UserDTO.SignupRequest(
                    name, email, password, phone, address
            );
            UserDTO.UserResponse userResponse = userService.signup(signupRequest);

            // Store user info in session
            session.setAttribute("userId", userResponse.getId());
            session.setAttribute("userName", userResponse.getName());
            session.setAttribute("userEmail", userResponse.getEmail());

            return "redirect:/user/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            model.addAttribute("address", address);
            return "user-signup";
        }
    }

    /**
     * Show User Profile
     */
    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/user/login";
        }

        try {
            // Get user directly (not Optional)
            User user = userService.getUserById(userId);
            model.addAttribute("user", user);
            return "user-profile";
        } catch (RuntimeException e) {
            // If user not found, redirect to login
            session.invalidate();
            return "redirect:/user/login";
        }
    }

    /**
     * Show Edit Profile Page
     */
    @GetMapping("/edit-profile")
    public String showEditProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/user/login";
        }

        try {
            User user = userService.getUserById(userId);
            model.addAttribute("user", user);
            return "user-edit-profile";
        } catch (RuntimeException e) {
            session.invalidate();
            return "redirect:/user/login";
        }
    }

    /**
     * Process Profile Update
     */
    @PostMapping("/edit-profile")
    public String updateProfile(@RequestParam Long userId,
                                @RequestParam String name,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String address,
                                HttpSession session,
                                Model model) {
        // Verify session user matches
        Long sessionUserId = (Long) session.getAttribute("userId");
        if (sessionUserId == null || !sessionUserId.equals(userId)) {
            return "redirect:/user/login";
        }

        try {
            UserDTO.UpdateProfileRequest updateRequest = new UserDTO.UpdateProfileRequest(
                    name, phone, address
            );
            UserDTO.UserResponse userResponse = userService.updateProfile(userId, updateRequest);

            // Update session with new name
            session.setAttribute("userName", userResponse.getName());

            model.addAttribute("success", "Profile updated successfully!");
            return "redirect:/user/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            User user = userService.getUserById(userId);
            model.addAttribute("user", user);
            return "user-edit-profile";
        }
    }

    /**
     * Logout
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/user/login";
    }
}