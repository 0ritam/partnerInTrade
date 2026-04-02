package com.partner_in_trade.trade.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.partner_in_trade.trade.services.JwtService;

/**
 * Controller for JWT token validation endpoints
 */
@RestController
@RequestMapping("/api/v1/jwt")
@Tag(name = "JWT Authentication", description = "APIs for JWT token validation")
public class JWTController {
    
    @Autowired
    private JwtService jwtService;
    
    /**
     * Validate JWT token endpoint
     * @param token JWT token from Authorization header
     * @return true if token is valid, false otherwise
     */
    @Operation(summary = "Validate JWT token", description = "Validates a JWT token and returns whether it is valid or not")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token validation result returned"),
        @ApiResponse(responseCode = "400", description = "Invalid token format"),
        @ApiResponse(responseCode = "401", description = "Token missing")
    })
    @GetMapping("/validate_token")
    public ResponseEntity<Boolean> validateToken(
        @Parameter(description = "JWT token with Bearer prefix", required = true)
        @RequestHeader("Authorization") String token) {
        try {
            // Remove "Bearer " prefix if present
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            Boolean isValid = jwtService.validateToken(token);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }
}
