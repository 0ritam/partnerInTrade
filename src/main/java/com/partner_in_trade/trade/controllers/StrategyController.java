package com.partner_in_trade.trade.controllers;

import com.partner_in_trade.trade.dto.PaginatedStrategyResponse;
import com.partner_in_trade.trade.entities.Strategy;
import com.partner_in_trade.trade.services.StrategyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/strategies")
@Tag(name = "Strategy Management", description = "APIs for managing trading strategies")
public class StrategyController {

    private final StrategyService strategyService;

    @Autowired
    public StrategyController(StrategyService strategyService) {
        this.strategyService = strategyService;
    }

    @PostMapping("/add")
    @Operation(summary = "Create a new strategy", description = "Creates a new trading strategy")
    public ResponseEntity<Strategy> createStrategy(
            @Valid @RequestBody Strategy strategy) {
        Strategy newStrategy = strategyService.createStrategy(strategy);
        return new ResponseEntity<>(newStrategy, HttpStatus.CREATED);
    }

    @GetMapping("/{strategyId}")
    @Operation(summary = "Get a strategy by ID", description = "Retrieves a specific strategy by its ID")
    public ResponseEntity<Strategy> getStrategyById(
            @Parameter(description = "ID of the strategy to retrieve")
            @PathVariable Long strategyId) {
        Strategy strategy = strategyService.getStrategyById(strategyId);
        return ResponseEntity.ok(strategy);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all strategies for a user", description = "Retrieves all strategies belonging to a specific user with pagination")
    public ResponseEntity<PaginatedStrategyResponse> getStrategiesByUserId(
            @Parameter(description = "ID of the user")
            @PathVariable Long userId,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default: 20)")
            @RequestParam(required = false) Integer size) {
        Page<Strategy> strategiesPage = strategyService.getStrategiesByUserId(userId, page, size);
        
        PaginatedStrategyResponse response = new PaginatedStrategyResponse(
            strategiesPage.getContent(),
            new PaginatedStrategyResponse.PageableInfo(
                strategiesPage.getNumber(),
                strategiesPage.getSize(),
                strategiesPage.getTotalElements()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @Operation(summary = "Get all strategies", description = "Retrieves all trading strategies with pagination")
    public ResponseEntity<PaginatedStrategyResponse> getAllStrategies(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default: 20)")
            @RequestParam(required = false) Integer size) {
        Page<Strategy> strategiesPage = strategyService.getAllStrategies(page, size);
        
        PaginatedStrategyResponse response = new PaginatedStrategyResponse(
            strategiesPage.getContent(),
            new PaginatedStrategyResponse.PageableInfo(
                strategiesPage.getNumber(),
                strategiesPage.getSize(),
                strategiesPage.getTotalElements()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get strategies by type", description = "Retrieves all strategies of a specific type with pagination")
    public ResponseEntity<PaginatedStrategyResponse> getStrategiesByType(
            @Parameter(description = "Type of strategy to filter by")
            @PathVariable String type,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default: 20)")
            @RequestParam(required = false) Integer size) {
        Page<Strategy> strategiesPage = strategyService.getStrategiesByType(type, page, size);
        
        PaginatedStrategyResponse response = new PaginatedStrategyResponse(
            strategiesPage.getContent(),
            new PaginatedStrategyResponse.PageableInfo(
                strategiesPage.getNumber(),
                strategiesPage.getSize(),
                strategiesPage.getTotalElements()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/timeframe/{timeframe}")
    @Operation(summary = "Get strategies by timeframe", description = "Retrieves all strategies for a specific timeframe with pagination")
    public ResponseEntity<PaginatedStrategyResponse> getStrategiesByTimeframe(
            @Parameter(description = "Timeframe to filter by")
            @PathVariable String timeframe,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default: 20)")
            @RequestParam(required = false) Integer size) {
        Page<Strategy> strategiesPage = strategyService.getStrategiesByTimeframe(timeframe, page, size);
        
        PaginatedStrategyResponse response = new PaginatedStrategyResponse(
            strategiesPage.getContent(),
            new PaginatedStrategyResponse.PageableInfo(
                strategiesPage.getNumber(),
                strategiesPage.getSize(),
                strategiesPage.getTotalElements()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tag/{tag}")
    @Operation(summary = "Get strategies by tag", description = "Retrieves all strategies containing a specific tag with pagination")
    public ResponseEntity<PaginatedStrategyResponse> getStrategiesByTag(
            @Parameter(description = "Tag to search for")
            @PathVariable String tag,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (default: 20)")
            @RequestParam(required = false) Integer size) {
        Page<Strategy> strategiesPage = strategyService.getStrategiesByTag(tag, page, size);
        
        PaginatedStrategyResponse response = new PaginatedStrategyResponse(
            strategiesPage.getContent(),
            new PaginatedStrategyResponse.PageableInfo(
                strategiesPage.getNumber(),
                strategiesPage.getSize(),
                strategiesPage.getTotalElements()
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{strategyId}")
    @Operation(summary = "Update a strategy", description = "Updates an existing strategy")
    public ResponseEntity<Strategy> updateStrategy(
            @Parameter(description = "ID of the strategy to update")
            @PathVariable Long strategyId,
            @Valid @RequestBody Strategy strategy) {
        Strategy updatedStrategy = strategyService.updateStrategy(strategyId, strategy);
        return ResponseEntity.ok(updatedStrategy);
    }

    @DeleteMapping("/{strategyId}")
    @Operation(summary = "Delete a strategy", description = "Deletes a strategy by its ID")
    public ResponseEntity<Void> deleteStrategy(
            @Parameter(description = "ID of the strategy to delete")
            @PathVariable Long strategyId) {
        strategyService.deleteStrategy(strategyId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}/count")
    @Operation(summary = "Count strategies for a user", description = "Returns the number of strategies belonging to a specific user")
    public ResponseEntity<Long> countStrategiesByUserId(
            @Parameter(description = "ID of the user")
            @PathVariable Long userId) {
        long count = strategyService.countStrategiesByUserId(userId);
        return ResponseEntity.ok(count);
    }
}
