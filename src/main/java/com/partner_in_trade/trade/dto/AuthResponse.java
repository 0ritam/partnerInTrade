package com.partner_in_trade.trade.dto;

import com.partner_in_trade.trade.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Authentication response containing JWT token and user information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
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
    private long expiresIn;
    
    /**
     * User information
     */
    private UserInfo user;
    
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
     * Create AuthResponse from user and token
     * @param user User entity
     * @param token JWT token
     * @param expiresIn token expiration time
     * @return AuthResponse
     */
    public static AuthResponse from(User user, String token, long expiresIn) {
        return new AuthResponse(token, "Bearer", expiresIn, UserInfo.fromUser(user));
    }
}