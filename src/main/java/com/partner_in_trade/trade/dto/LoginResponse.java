package com.partner_in_trade.trade.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.partner_in_trade.trade.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login response that flattens authentication data at the top level
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {
    
    /**
     * Indicates if the login was successful
     */
    private boolean success;
    
    /**
     * Human-readable message describing the result
     */
    private String message;
    
    /**
     * JWT access token
     */
    private String accessToken;
    
    /**
     * Token type (typically "Bearer")
     */
    private String tokenType = "Bearer";
    
    /**
     * Token expiration time in milliseconds
     */
    private Long expiresIn;
    
    /**
     * User information
     */
    private UserInfo user;
    
    /**
     * Optional error code for programmatic error handling
     */
    private String errorCode;
    
    /**
     * User information for response (without sensitive data)
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String email;
        private String name;
        
        /**
         * Create UserInfo from User entity
         * @param user User entity
         * @return UserInfo DTO
         */
        public static UserInfo fromUser(User user) {
            return new UserInfo(user.getId(), user.getEmail(), user.getName());
        }
    }
    
    /**
     * Create successful login response from AuthResponse
     * @param authResponse AuthResponse containing token and user info
     * @param message success message
     * @return LoginResponse
     */
    public static LoginResponse success(String message, AuthResponse authResponse) {
        return new LoginResponse(
            true,
            message,
            authResponse.getAccessToken(),
            authResponse.getTokenType(),
            authResponse.getExpiresIn(),
            UserInfo.fromUser(getUserFromAuthResponse(authResponse)),
            null
        );
    }
    
    /**
     * Create successful login response from user and token details
     * @param message success message
     * @param user User entity
     * @param token JWT token
     * @param expiresIn token expiration time
     * @return LoginResponse
     */
    public static LoginResponse success(String message, User user, String token, long expiresIn) {
        return new LoginResponse(
            true,
            message,
            token,
            "Bearer",
            expiresIn,
            UserInfo.fromUser(user),
            null
        );
    }
    
    /**
     * Create error login response
     * @param message error message
     * @param errorCode error code
     * @return LoginResponse
     */
    public static LoginResponse error(String message, String errorCode) {
        return new LoginResponse(
            false,
            message,
            null,
            null,
            null,
            null,
            errorCode
        );
    }
    
    /**
     * Create error login response with just message
     * @param message error message
     * @return LoginResponse
     */
    public static LoginResponse error(String message) {
        return error(message, null);
    }
    
    /**
     * Helper method to extract User from AuthResponse
     * This is a temporary helper until we refactor to use LoginResponse directly
     */
    private static User getUserFromAuthResponse(AuthResponse authResponse) {
        // Create a User object from the UserInfo in AuthResponse
        User user = new User();
        user.setId(authResponse.getUser().getId());
        user.setEmail(authResponse.getUser().getEmail());
        user.setName(authResponse.getUser().getName());
        return user;
    }
}