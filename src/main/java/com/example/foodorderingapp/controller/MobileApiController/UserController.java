package com.example.foodorderingapp.controller.MobileApiController;

import com.example.foodorderingapp.DTO.UserDTO;
import com.example.foodorderingapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API Controller for User operations
 * All endpoints return standardized ApiResponse objects
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // Allow mobile app access - configure properly in production
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * User Signup Endpoint
     * POST /api/users/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<UserDTO.ApiResponse<UserDTO.UserResponse>> signup(
            @Valid @RequestBody UserDTO.SignupRequest signupRequest) {

        UserDTO.UserResponse userResponse = userService.signup(signupRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserDTO.ApiResponse.success("User registered successfully", userResponse));
    }

    /**
     * User Login Endpoint
     * POST /api/users/login
     */
    @PostMapping("/login")
    public ResponseEntity<UserDTO.ApiResponse<UserDTO.UserResponse>> login(
            @Valid @RequestBody UserDTO.LoginRequest loginRequest) {

        UserDTO.UserResponse userResponse = userService.login(loginRequest);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Login successful", userResponse)
        );
    }

    /**
     * Get User Profile by ID
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO.ApiResponse<UserDTO.UserResponse>> getUserProfile(
            @PathVariable Long id) {

        UserDTO.UserResponse userResponse = userService.getUserResponseById(id);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("User found", userResponse)
        );
    }

    /**
     * Update User Profile
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO.ApiResponse<UserDTO.UserResponse>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UserDTO.UpdateProfileRequest updateRequest) {

        UserDTO.UserResponse userResponse = userService.updateProfile(id, updateRequest);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Profile updated successfully", userResponse)
        );
    }

    /**
     * Change User Password
     * POST /api/users/{id}/change-password
     */
    @PostMapping("/{id}/change-password")
    public ResponseEntity<UserDTO.ApiResponse<Object>> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody UserDTO.ChangePasswordRequest changePasswordRequest) {

        userService.changePassword(id, changePasswordRequest);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Password changed successfully")
        );
    }

    /**
     * Check Email Availability
     * GET /api/users/check-email?email=test@example.com
     */
    @GetMapping("/check-email")
    public ResponseEntity<UserDTO.ApiResponse<UserDTO.EmailCheckResponse>> checkEmail(
            @RequestParam String email) {

        boolean exists = userService.emailExists(email);

        UserDTO.EmailCheckResponse response = new UserDTO.EmailCheckResponse(
                exists,
                exists ? "Email already registered" : "Email available"
        );

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success(response.getMessage(), response)
        );
    }

    /**
     * Get All Users (Admin endpoint)
     * GET /api/users
     */
    @GetMapping
    public ResponseEntity<UserDTO.ApiResponse<List<UserDTO.UserResponse>>> getAllUsers() {

        List<UserDTO.UserResponse> users = userService.getAllUsers();

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Users retrieved successfully", users)
        );
    }

    /**
     * Search Users
     * GET /api/users/search?term=john
     */
    @GetMapping("/search")
    public ResponseEntity<UserDTO.ApiResponse<List<UserDTO.UserResponse>>> searchUsers(
            @RequestParam String term) {

        List<UserDTO.UserResponse> users = userService.searchUsers(term);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Search completed", users)
        );
    }

    /**
     * Delete User Account
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<UserDTO.ApiResponse<Object>> deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("User account deleted successfully")
        );
    }

    /**
     * Deactivate User Account
     * POST /api/users/{id}/deactivate
     */
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<UserDTO.ApiResponse<Object>> deactivateUser(@PathVariable Long id) {

        userService.deactivateUser(id);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("User account deactivated successfully")
        );
    }

    /**
     * Reset Password
     * POST /api/users/reset-password
     */
    @PostMapping("/reset-password")
    public ResponseEntity<UserDTO.ApiResponse<Object>> resetPassword(
            @RequestParam String email) {

        String newPassword = userService.resetPassword(email);

        // In production, don't return the password - send via email
        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Password reset successful. Check your email for new password.")
        );
    }

    /**
     * Get User Count
     * GET /api/users/count
     */
    @GetMapping("/count")
    public ResponseEntity<UserDTO.ApiResponse<Long>> getUserCount() {

        long count = userService.getUserCount();

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("Total users", count)
        );
    }

    /**
     * Check if User Exists
     * GET /api/users/{id}/exists
     */
    @GetMapping("/{id}/exists")
    public ResponseEntity<UserDTO.ApiResponse<Boolean>> userExists(@PathVariable Long id) {

        boolean exists = userService.userExists(id);

        return ResponseEntity.ok(
                UserDTO.ApiResponse.success(
                        exists ? "User exists" : "User does not exist",
                        exists
                )
        );
    }

    /**
     * Health Check Endpoint
     * GET /api/users/health
     */
    @GetMapping("/health")
    public ResponseEntity<UserDTO.ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(
                UserDTO.ApiResponse.success("User API is running", "OK")
        );
    }
}