package com.example.foodorderingapp.service;

import com.example.foodorderingapp.model.User;
import com.example.foodorderingapp.repository.UserRepository;
import com.example.foodorderingapp.DTO.UserDTO;
import com.example.foodorderingapp.exception.UserNotFoundException;
import com.example.foodorderingapp.exception.DuplicateEmailException;
import com.example.foodorderingapp.exception.InvalidCredentialsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    

    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    
    /**
     * Register a new user
     * @param signupRequest - User registration data
     * @return UserResponse with user details
     * @throws DuplicateEmailException if email already exists
     */
    public UserDTO.UserResponse signup(UserDTO.SignupRequest signupRequest) {
        // Check if email already exists
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + signupRequest.getEmail());
        }
        
        // Validate password confirmation if needed
        // You can add this logic in the controller or here
        
        // Create new user
        User user = new User();
        user.setName(signupRequest.getName());
        user.setEmail(signupRequest.getEmail().toLowerCase().trim());
        
        // TODO: In production, hash the password using BCrypt
        // user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setPassword(signupRequest.getPassword()); // Plain text for now - NOT SECURE!
        
        user.setPhone(signupRequest.getPhone());
        user.setAddress(signupRequest.getAddress());
        
        // Save user to database
        User savedUser = userRepository.save(user);
        
        // Return user response without password
        return mapToUserResponse(savedUser);
    }
    
    /**
     * Authenticate user login
     * @param loginRequest - Login credentials
     * @return UserResponse with user details
     * @throws InvalidCredentialsException if credentials are invalid
     */
    public UserDTO.UserResponse login(UserDTO.LoginRequest loginRequest) {
        // Find user by email
        User user = userRepository.findByEmail(loginRequest.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        
        // Verify password
        // TODO: In production, use BCrypt to compare passwords
        // if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
        //     throw new InvalidCredentialsException("Invalid email or password");
        // }
        
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        // Return user response
        return mapToUserResponse(user);
    }
    
    /**
     * Get user by ID
     * @param userId - User ID
     * @return User entity
     * @throws UserNotFoundException if user not found
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
    }
    
    /**
     * Get user response by ID
     * @param userId - User ID
     * @return UserResponse DTO
     */
    public UserDTO.UserResponse getUserResponseById(Long userId) {
        User user = getUserById(userId);
        return mapToUserResponse(user);
    }
    
    /**
     * Get user by email
     * @param email - User email
     * @return Optional User entity
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase().trim());
    }
    
    /**
     * Update user profile
     * @param userId - User ID
     * @param updateRequest - Updated user data
     * @return Updated UserResponse
     * @throws UserNotFoundException if user not found
     */
    public UserDTO.UserResponse updateProfile(Long userId, UserDTO.UpdateProfileRequest updateRequest) {
        User user = getUserById(userId);
        
        // Update only non-null fields
        if (updateRequest.getName() != null && !updateRequest.getName().isBlank()) {
            user.setName(updateRequest.getName());
        }
        
        if (updateRequest.getPhone() != null && !updateRequest.getPhone().isBlank()) {
            user.setPhone(updateRequest.getPhone());
        }
        
        if (updateRequest.getAddress() != null && !updateRequest.getAddress().isBlank()) {
            user.setAddress(updateRequest.getAddress());
        }
        
        // Save updated user
        User updatedUser = userRepository.save(user);
        
        return mapToUserResponse(updatedUser);
    }
    
    /**
     * Change user password
     * @param userId - User ID
     * @param changePasswordRequest - Password change data
     * @throws UserNotFoundException if user not found
     * @throws InvalidCredentialsException if current password is wrong
     */
    public void changePassword(Long userId, UserDTO.ChangePasswordRequest changePasswordRequest) {
        User user = getUserById(userId);
        
        // Verify current password
        // TODO: Use BCrypt in production
        if (!user.getPassword().equals(changePasswordRequest.getCurrentPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }
        
        // Verify new password confirmation
        if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }
        
        // Update password
        // TODO: Hash password with BCrypt in production
        user.setPassword(changePasswordRequest.getNewPassword());
        userRepository.save(user);
    }
    
    /**
     * Check if email exists
     * @param email - Email to check
     * @return true if email exists, false otherwise
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.toLowerCase().trim());
    }
    
    /**
     * Get all users (Admin function)
     * @return List of all users
     */
    public List<UserDTO.UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Delete user account
     * @param userId - User ID to delete
     * @throws UserNotFoundException if user not found
     */
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        userRepository.delete(user);
    }
    
    /**
     * Soft delete user (deactivate account)
     * You can implement this by adding an 'active' field to User model
     */
    public void deactivateUser(Long userId) {
        User user = getUserById(userId);
        // user.setActive(false);
        // userRepository.save(user);
        // For now, we'll use hard delete
        userRepository.delete(user);
    }
    
    /**
     * Get total user count
     * @return Total number of users
     */
    public long getUserCount() {
        return userRepository.count();
    }
    
    /**
     * Search users by name or email
     * @param searchTerm - Search term
     * @return List of matching users
     */
    public List<UserDTO.UserResponse> searchUsers(String searchTerm) {
        // You'll need to add this method to UserRepository
        // For now, get all and filter
        return userRepository.findAll().stream()
                .filter(user -> 
                    user.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    user.getEmail().toLowerCase().contains(searchTerm.toLowerCase())
                )
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Verify user exists
     * @param userId - User ID
     * @return true if user exists, false otherwise
     */
    public boolean userExists(Long userId) {
        return userRepository.existsById(userId);
    }
    
    /**
     * Map User entity to UserResponse DTO
     * @param user - User entity
     * @return UserResponse DTO
     */
    private UserDTO.UserResponse mapToUserResponse(User user) {
        String formattedDate = user.getCreatedAt() != null 
            ? user.getCreatedAt().format(DATE_FORMATTER) 
            : null;
            
        return new UserDTO.UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getAddress(),
            formattedDate
        );
    }
    
    /**
     * Validate email format (additional validation)
     * @param email - Email to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email != null && email.matches(emailRegex);
    }
    
    /**
     * Generate random password (for password reset)
     * @return Random password
     */
    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();
        
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }
    
    /**
     * Reset password (send new password via email - implement email service)
     * @param email - User email
     * @return New temporary password
     */
    public String resetPassword(String email) {
        User user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new UserNotFoundException("No user found with email: " + email));
        
        String newPassword = generateRandomPassword();
        
        // TODO: Hash password with BCrypt
        user.setPassword(newPassword);
        userRepository.save(user);
        
        // TODO: Send email with new password using EmailService
        // emailService.sendPasswordResetEmail(user.getEmail(), newPassword);
        
        return newPassword; // In production, don't return this - send via email only
    }
}