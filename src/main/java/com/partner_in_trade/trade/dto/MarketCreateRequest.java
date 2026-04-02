package com.partner_in_trade.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MarketCreateRequest {
    
    @NotBlank(message = "Market name is required")
    @Size(max = 25, message = "Market name must not exceed 25 characters")
    private String name;
    
    @NotNull(message = "User ID is required")
    private Long userId;
}