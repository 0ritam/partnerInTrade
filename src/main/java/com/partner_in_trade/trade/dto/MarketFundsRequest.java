package com.partner_in_trade.trade.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for adding funds to a market")
public class MarketFundsRequest {
    
    @NotNull(message = "Funds amount is required")
    @Positive(message = "Funds amount must be positive")
    @Schema(description = "Amount of funds to add", example = "1000.0", required = true)
    private Double funds;
    
    @Schema(description = "Currency for the funds (optional)", example = "USD", required = false)
    private String currency;
}