package com.partner_in_trade.trade.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.partner_in_trade.trade.dto.MarketCreateRequest;
import com.partner_in_trade.trade.dto.MarketFundsRequest;
import com.partner_in_trade.trade.entities.Market;
import com.partner_in_trade.trade.services.MarketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/markets")
@Tag(name = "Market Management", description = "APIs for managing trading markets and funds")
public class MarketController {

    @Autowired
    private MarketService marketService;

    /**
     * Create a new market with just name and userId
     * @param request contains market name and userId
     * @return created market
     */
    @Operation(summary = "Create a new market", description = "Creates a new market for a user with specified name")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Market created successfully",
                    content = @Content(schema = @Schema(implementation = Market.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @PostMapping("/create")
    public ResponseEntity<Market> createMarket(
        @Parameter(description = "Market creation request containing name and userId", required = true)
        @Valid @RequestBody MarketCreateRequest request) {
        Market newMarket = marketService.createMarket(request.getName(), request.getUserId());
        return ResponseEntity.ok(newMarket);
    }

    /**
     * Add funds to a market and activate it
     * @param marketId the market ID
     * @param request contains funds amount
     * @return updated market
     */
    @Operation(summary = "Add funds to a market", description = "Adds funds to a market and activates it")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Funds added successfully",
                    content = @Content(schema = @Schema(implementation = Market.class))),
        @ApiResponse(responseCode = "400", description = "Invalid funds amount"),
        @ApiResponse(responseCode = "404", description = "Market not found")
    })
    @PutMapping("/{marketId}/activate")
    public ResponseEntity<Market> activateMarket(
            @Parameter(description = "ID of the market to activate", required = true)
            @PathVariable Long marketId,
            @Parameter(description = "Funds amount to add", required = true)
            @Valid @RequestBody MarketFundsRequest request) {
        Market updatedMarket = marketService.addFundsAndSetCurrency(marketId, request.getFunds(), request.getCurrency());
        return ResponseEntity.ok(updatedMarket);
    }

    /**
     * Add funds to an existing market
     * @param marketId the market ID
     * @param request contains funds amount
     * @return updated market
     */
    @Operation(summary = "Add funds to a market", description = "Adds funds to an existing market without changing its currency")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Funds added successfully",
                    content = @Content(schema = @Schema(implementation = Market.class))),
        @ApiResponse(responseCode = "400", description = "Invalid funds amount"),
        @ApiResponse(responseCode = "403", description = "Unauthorized access"),
        @ApiResponse(responseCode = "404", description = "Market not found")
    })
    @PutMapping("/{marketId}/funds")
    public ResponseEntity<Market> addFunds(
            @Parameter(description = "ID of the market to add funds to", required = true)
            @PathVariable Long marketId,
            @Parameter(description = "Funds request containing amount to add", required = true)
            @Valid @RequestBody MarketFundsRequest request) {
        Market updatedMarket = marketService.addFunds(marketId, request.getFunds());
        return ResponseEntity.ok(updatedMarket);
    }

    /**
     * Get all markets for a user
     * @param userId the user's ID
     * @param activeOnly if true, returns only active markets
     * @return list of markets
     */
    @Operation(summary = "Get user markets", description = "Retrieves all markets for a specific user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Markets retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Market.class))),
        @ApiResponse(responseCode = "403", description = "Unauthorized access")
    })
    @GetMapping
    public ResponseEntity<List<Market>> getMarkets(
            @Parameter(description = "ID of the user to get markets for", required = true)
            @RequestParam Long userId) {
        List<Market> markets = marketService.getAllMarkets(userId);
        return ResponseEntity.ok(markets);
    }
}