package com.example.foodorderingapp.exception;

import com.example.foodorderingapp.DTO.UserDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global Exception Handler for REST API
 * Handles all exceptions and returns standardized error responses
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handle UserNotFoundException
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleUserNotFoundException(
            UserNotFoundException ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            ex.getMessage(),
            null
        );
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handle DuplicateEmailException
     */
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleDuplicateEmailException(
            DuplicateEmailException ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            ex.getMessage(),
            null
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle InvalidCredentialsException
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleInvalidCredentialsException(
            InvalidCredentialsException ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            ex.getMessage(),
            null
        );
        
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    
    /**
     * Handle ResourceNotFoundException
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            ex.getMessage(),
            null
        );
        
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handle Validation Errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<UserDTO.ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        UserDTO.ApiResponse<Map<String, String>> response = new UserDTO.ApiResponse<>(
            false, 
            "Validation failed",
            errors
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            ex.getMessage(),
            null
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleGlobalException(
            Exception ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            "An error occurred: " + ex.getMessage(),
            null
        );
        
        // Log the exception for debugging
        ex.printStackTrace();
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Handle RuntimeException
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<UserDTO.ApiResponse<Object>> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        
        UserDTO.ApiResponse<Object> response = new UserDTO.ApiResponse<>(
            false, 
            ex.getMessage(),
            null
        );
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}