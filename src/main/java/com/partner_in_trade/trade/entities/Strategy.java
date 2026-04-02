package com.partner_in_trade.trade.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "strategies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Strategy {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message = "Type is required")
    @Column(nullable = false)
    private String type;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @NotBlank(message = "Timeframe is required")
    @Column(nullable = false)
    private String timeframe;
    
    @ElementCollection
    @CollectionTable(name = "strategy_tags", joinColumns = @JoinColumn(name = "strategy_id"))
    @Column(name = "tag")
    private List<String> tags;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "trades_taken", nullable = false, columnDefinition = "INTEGER DEFAULT 0", updatable = false)
    private int tradesTaken = 0;
    
    @Column(name = "trades_won", nullable = false, columnDefinition = "INTEGER DEFAULT 0", updatable = false)
    private int tradesWon = 0;
    
    @Column(name = "trades_lost", nullable = false, columnDefinition = "INTEGER DEFAULT 0", updatable = false)
    private int tradesLost = 0;
    
    @Column(name = "accuracy", nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.0", updatable = false)
    private double accuracy = 0.0;
    
    @Column(name = "profit_factor", nullable = false, columnDefinition = "DOUBLE PRECISION DEFAULT 0.0", updatable = false)
    private double profitFactor = 0.0;
    
    /**
     * Calculate and update accuracy based on won and lost trades
     * This method should be called whenever trade statistics are updated
     */
    public void calculateAccuracy() {
        if (tradesTaken > 0) {
            this.accuracy = ((double) tradesWon / tradesTaken) * 100.0;
        } else {
            this.accuracy = 0.0;
        }
    }
    
    /**
     * Calculate and update profit factor based on won and lost trades
     * Profit factor is calculated as the ratio of won trades to lost trades
     * A value > 1.0 indicates more wins than losses
     */
    public void calculateProfitFactor() {
        if (tradesLost > 0) {
            this.profitFactor = (double) tradesWon / tradesLost;
        } else if (tradesWon > 0) {
            this.profitFactor = tradesWon; // No losses, so factor equals number of wins
        } else {
            this.profitFactor = 0.0; // No trades at all
        }
    }
    
    /**
     * Update trade statistics and recalculate accuracy
     * @param won number of won trades
     * @param lost number of lost trades
     */
    public void updateTradeStatistics(int won, int lost) {
        this.tradesWon = won;
        this.tradesLost = lost;
        this.tradesTaken = won + lost;
        calculateAccuracy();
        calculateProfitFactor();
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateAccuracy();
        calculateProfitFactor();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}