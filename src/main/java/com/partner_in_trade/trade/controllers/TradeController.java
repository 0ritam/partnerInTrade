package com.partner_in_trade.trade.controllers;

import com.partner_in_trade.trade.entities.Trade;
import com.partner_in_trade.trade.enums.TradeStatus;
import com.partner_in_trade.trade.services.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trades")
@Tag(name = "Trade Management", description = "APIs for managing trades")
public class TradeController {

    private final TradeService tradeService;

    @Autowired
    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/add")
    @Operation(summary = "Create a new trade", description = "Creates a new trade entry in the specified market")
    public ResponseEntity<Trade> createTrade(
            @Valid @RequestBody Trade trade) {
        Trade newTrade = tradeService.createTrade(trade);
        return new ResponseEntity<>(newTrade, HttpStatus.CREATED);
    }

    @GetMapping("/{tradeId}")
    @Operation(summary = "Get a trade by ID", description = "Retrieves a specific trade by its ID")
    public ResponseEntity<Trade> getTradeById(
            @Parameter(description = "ID of the trade to retrieve")
            @PathVariable String tradeId) {
        Trade trade = tradeService.getTradeById(tradeId);
        return ResponseEntity.ok(trade);
    }

    @GetMapping("/market/{marketId}")
    @Operation(summary = "Get all trades in a market", description = "Retrieves all trades for a specific market")
    public ResponseEntity<List<Trade>> getTradesByMarketId(
            @Parameter(description = "ID of the market")
            @PathVariable Long marketId) {
        List<Trade> trades = tradeService.getTradesByMarketId(marketId);
        return ResponseEntity.ok(trades);
    }

    @GetMapping("/market/{marketId}/status/{status}")
    @Operation(summary = "Get trades by market and status", description = "Retrieves trades filtered by market ID and trade status")
    public ResponseEntity<List<Trade>> getTradesByMarketIdAndStatus(
            @Parameter(description = "ID of the market")
            @PathVariable Long marketId,
            @Parameter(description = "Status of the trades to retrieve")
            @PathVariable TradeStatus status) {
        List<Trade> trades = tradeService.getTradesByMarketIdAndStatus(marketId, status);
        return ResponseEntity.ok(trades);
    }

    @PutMapping("/{tradeId}")
    @Operation(summary = "Update a trade", description = "Updates an existing trade's details")
    public ResponseEntity<Trade> updateTrade(
            @Parameter(description = "ID of the trade to update")
            @PathVariable String tradeId,
            @Valid @RequestBody Trade tradeDetails) {
        Trade updatedTrade = tradeService.updateTrade(tradeId, tradeDetails);
        return ResponseEntity.ok(updatedTrade);
    }

    @DeleteMapping("/{tradeId}")
    @Operation(summary = "Delete a trade", description = "Deletes a trade by its ID")
    public ResponseEntity<Void> deleteTrade(
            @Parameter(description = "ID of the trade to delete")
            @PathVariable String tradeId) {
        tradeService.deleteTrade(tradeId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalState(IllegalStateException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
