package com.partner_in_trade.trade.entities;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.partner_in_trade.trade.enums.ConfidenceLevel;
import com.partner_in_trade.trade.enums.Direction;
import com.partner_in_trade.trade.enums.TradeResult;
import com.partner_in_trade.trade.enums.TradeStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
//@ToString(exclude = "market")
//@EqualsAndHashCode(exclude = "market")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = true)
    private String exitType; // TP, SL, Manual Exit

    @NotNull
    private String symbol;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Direction direction;

    private String session; // NY, LON, etc.

    @NotNull
    private String currency; // USD, EUR, etc.

    @NotNull
    private LocalDateTime entryDate;

    @UpdateTimestamp
    private LocalDateTime exitDate;

    @NotNull
    @Positive
    @Schema(type = "number", format = "double")
    private Double entryPrice;

    @Schema(type = "number", format = "double")
    private Double exitPrice;

    @NotNull
    @Positive
    @Schema(type = "number", format = "double", description = "Position size (quantity/volume of the trade)")
    private Double positionSize;

    @Schema(type = "number", format = "double")
    @Column(updatable = false)
    private Double resultInValue; // Profit/Loss amount (auto-calculated)

    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private TradeResult result; // Auto-calculated based on resultInValue

    @Schema(type = "number", format = "double")
    @Column(updatable = false)
    private Double resultInPercentage; // Auto-calculated

    @NotNull
    private Long marketId;

    @Schema(type = "number", format = "double")
    private Double stopLoss;

    @Schema(type = "number", format = "double")
    private Double takeProfit;

    @Schema(type = "number", format = "double")
    private Double riskRewardRatio;

    @NotNull
    private String strategyUsed;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @NotNull
    private Long strategyId;

    @NotNull
    @Column(nullable = false)
    private Long userId;

    @NotNull
    private String marketName;

    private List<String> screenshot; // URL or file paths stored as array

    @NotNull
    private String timeframe;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    private ConfidenceLevel confidenceLevel = ConfidenceLevel.MEDIUM;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    private TradeStatus status = TradeStatus.OPEN;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private String emotion;
    
    /**
     * Calculate trade results when status is CLOSED
     * This method should be called before saving when trade status changes to CLOSED
     */
    public void calculateTradeResults() {
        if (status == TradeStatus.CLOSED && exitPrice != null && entryPrice != null && positionSize != null) {
            // Calculate resultInValue based on direction
            if (direction == Direction.LONG) {
                this.resultInValue = (exitPrice - entryPrice) * positionSize;
            } else if (direction == Direction.SHORT) {
                this.resultInValue = (entryPrice - exitPrice) * positionSize;
            }
            
            // Calculate resultInPercentage
            if (entryPrice != 0) {
                this.resultInPercentage = (this.resultInValue / (entryPrice * positionSize)) * 100;
            }
            
            // Determine trade result (PROFIT/LOSS/BREAK_EVEN)
            if (this.resultInValue > 0) {
                this.result = TradeResult.PROFIT;
            } else if (this.resultInValue < 0) {
                this.result = TradeResult.LOSS;
            } else {
                this.result = TradeResult.BREAK_EVEN;
            }
        } else if (status == TradeStatus.OPEN) {
            // Reset calculated fields for open trades
            this.resultInValue = null;
            this.resultInPercentage = null;
            this.result = null;
        }
    }
    
    @PrePersist
    @PreUpdate
    protected void onSave() {
        calculateTradeResults();
    }
}
