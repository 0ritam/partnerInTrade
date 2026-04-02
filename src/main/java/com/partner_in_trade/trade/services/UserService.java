package com.partner_in_trade.trade.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.partner_in_trade.trade.dto.AuthResponse;
import com.partner_in_trade.trade.entities.User;
import com.partner_in_trade.trade.repository.UserRepository;

@Service
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    
    /**
     * Validate raw password meets requirements
     * @param password raw password to validate
     * @throws IllegalArgumentException if password doesn't meet requirements
     */
    private void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }
    }
    
    /**
     * Create a new user
     * @param user the user to create
     * @return the created user with generated ID
     * @throws IllegalArgumentException if email already exists or password is invalid
     */
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("User with email " + user.getEmail() + " already exists");
        }
        
        // Validate password before hashing
        validatePassword(user.getPassword());
        
        // Hash the password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        return userRepository.save(user);
    }
    
    /**
     * Create a new user and generate JWT token (auto-login after registration)
     * @param user the user to create
     * @return AuthResponse containing JWT token and user info
     * @throws IllegalArgumentException if email already exists or password is invalid
     */
    public AuthResponse createUserAndGenerateToken(User user) {
        User createdUser = createUser(user);
        String token = jwtService.generateToken(createdUser.getId(), createdUser.getEmail());
        
        return AuthResponse.from(createdUser, token, jwtService.getExpirationTime());
    }
    
    /**
     * Authenticate user with email and password using BCrypt
     * @param email user email
     * @param password plain text password
     * @return Optional containing user if authentication successful
     */
    @Transactional(readOnly = true)
    public Optional<User> authenticateUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
            return userOpt;
        }
        return Optional.empty();
    }
    
    /**
     * Authenticate user and generate JWT token
     * @param email user email
     * @param password plain text password
     * @return AuthResponse containing JWT token and user info
     * @throws IllegalArgumentException if authentication fails
     */
    @Transactional(readOnly = true)
    public AuthResponse authenticateAndGenerateToken(String email, String password) {
        Optional<User> userOpt = authenticateUser(email, password);
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        User user = userOpt.get();
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        
        return AuthResponse.from(user, token, jwtService.getExpirationTime());
    }
    
    /**
     * Authenticate user and return components for flattened login response
     * @param email user email
     * @param password plain text password
     * @return LoginComponents containing user, token, and expiration details
     * @throws IllegalArgumentException if authentication fails
     */
    @Transactional(readOnly = true)
    public LoginComponents authenticateAndGetLoginComponents(String email, String password) {
        Optional<User> userOpt = authenticateUser(email, password);
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        User user = userOpt.get();
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        long expiresIn = jwtService.getExpirationTime();
        
        return new LoginComponents(user, token, expiresIn);
    }
    
    /**
     * Helper class to hold login components for flattened response
     */
    public static class LoginComponents {
        private final User user;
        private final String token;
        private final long expiresIn;
        
        public LoginComponents(User user, String token, long expiresIn) {
            this.user = user;
            this.token = token;
            this.expiresIn = expiresIn;
        }
        
        public User getUser() { return user; }
        public String getToken() { return token; }
        public long getExpiresIn() { return expiresIn; }
    }
    
    /**
     * Get user by ID
     * @param id the user ID
     * @return Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Get user by email
     * @param email the email address
     * @return Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    /**
     * Get all users
     * @return list of all users
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Update an existing user
     * @param id the user ID to update
     * @param updatedUser the updated user data
     * @return the updated user
     * @throws IllegalArgumentException if user not found or email conflict
     */
    public User updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + id + " not found"));
        
        // Check if email is being changed and if it conflicts with another user
        if (!existingUser.getEmail().equals(updatedUser.getEmail()) && 
            userRepository.existsByEmail(updatedUser.getEmail())) {
            throw new IllegalArgumentException("Email " + updatedUser.getEmail() + " is already in use");
        }
        
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setName(updatedUser.getName());
        // Only update password if it's being changed, validate and hash it
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            validatePassword(updatedUser.getPassword());
            existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }
        
        return userRepository.save(existingUser);
    }
    
    /**
     * Delete user by ID
     * @param id the user ID to delete
     * @throws IllegalArgumentException if user not found
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User with ID " + id + " not found");
        }
        userRepository.deleteById(id);
    }
    
    /**
     * Check if user exists by email
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean userExistsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * Get user count
     * @return total number of users
     */
    @Transactional(readOnly = true)
    public long getUserCount() {
        return userRepository.count();
    }
    
    /**
     * Verify if a raw password matches the stored hashed password for a user
     * @param userId the user ID
     * @param rawPassword the raw password to verify
     * @return true if password matches, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean verifyPassword(Long userId, String rawPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            return passwordEncoder.matches(rawPassword, userOpt.get().getPassword());
        }
        return false;
    }
}