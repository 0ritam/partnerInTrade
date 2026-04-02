package com.partner_in_trade.trade.controllers;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.partner_in_trade.trade.dto.AuthResponse;
import com.partner_in_trade.trade.dto.LoginRequest;
import com.partner_in_trade.trade.dto.LoginResponse;
import com.partner_in_trade.trade.entities.User;
import com.partner_in_trade.trade.security.RequireAuth;
import com.partner_in_trade.trade.services.UserService;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "*")
@Tag(name = "User Management", description = "APIs for managing users, authentication, and authorization")
public class UserController {
    
    private final UserService userService;
    
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @Operation(summary = "Get all users", description = "Retrieves a list of all users. Requires admin access.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = User.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Admin access required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Invalid or missing JWT token")
    })
    @GetMapping
    @RequireAuth("Admin access required")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/id/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        }
        return ResponseEntity.status(404)
                .body(null);
    }
    
    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        Optional<User> user = userService.getUserByEmail(email);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        }
        return ResponseEntity.status(404)
                .body(null);
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(null);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(null);
        }
    }
    
    @Operation(summary = "Create a new user", description = "Creates a new user account and returns authentication token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input or email already exists"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/create")
    public ResponseEntity<LoginResponse> createUser(
        @Parameter(description = "User details for registration", required = true)
        @RequestBody User user) {
        try {
            AuthResponse authResponse = userService.createUserAndGenerateToken(user);
            LoginResponse response = LoginResponse.success("User created and logged in successfully", authResponse);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(LoginResponse.error(e.getMessage(), "USER_CREATION_ERROR"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(LoginResponse.error("Failed to create user", "INTERNAL_SERVER_ERROR"));
        }
    }
    
    @Operation(summary = "Login user", description = "Authenticates user credentials and returns JWT token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid credentials"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
        @Parameter(description = "Login credentials", required = true)
        @RequestBody LoginRequest loginRequest) {
        try {
            UserService.LoginComponents loginComponents = userService.authenticateAndGetLoginComponents(
                loginRequest.getEmail(), 
                loginRequest.getPassword()
            );
            
            LoginResponse response = LoginResponse.success(
                "Login successful", 
                loginComponents.getUser(), 
                loginComponents.getToken(), 
                loginComponents.getExpiresIn()
            );
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(LoginResponse.error("Invalid email or password", "AUTHENTICATION_FAILED"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(LoginResponse.error("Login failed", "INTERNAL_SERVER_ERROR"));
        }
    }
}