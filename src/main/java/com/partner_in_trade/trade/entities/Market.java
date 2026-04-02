package com.partner_in_trade.trade.entities;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.partner_in_trade.trade.enums.TradeResult;
import io.swagger.v3.oas.annotations.media.Schema;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Market {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(type = "integer", format = "int64")
    private Long id;

    @Size(max = 25, message = "Name must not exceed 25 characters")
    private String name;

    @Schema(type = "number", format = "double")
    private Double funds;
    
    @Column(nullable = false)
    @Schema(type = "integer", format = "int64")
    private Long userId;
    
    @Schema(description = "The currency used in this market", example = "USD")
    private String currency; // Can be null
    
    @Column(name = "market_activated")
    private boolean marketActivated;
    
    @CreationTimestamp
    private Timestamp createdOn;
    
    @UpdateTimestamp
    private Timestamp updatedOn;
    
    @Schema(type = "integer", format = "int32")
    private Integer numberOfTrades = 0;

    @Schema(type = "number", format = "double")
    private Double winRate = 0.0;

    @Schema(type = "integer", format = "int32")
    private Integer wins = 0;

    @Schema(type = "integer", format = "int32")
    private Integer losses = 0;

    @Schema(type = "number", format = "double")
    private Double avgWin = 0.0;

    @Schema(type = "number", format = "double")
    private Double avgLoss = 0.0;

    @Schema(type = "number", format = "double")
    private Double profitFactor = 0.0;

    /**
     * Constructor for initial market creation
     * Creates a market with just name and userId, not activated yet
     * @param name market name
     * @param userId owner's user ID
     */
    public Market(String name, Long userId) {
        this.name = name;
        this.userId = userId;
        this.funds = 0.0;
        this.marketActivated = false; // Market starts as not activated until funds are added
    }
    
    /**
     * Add initial or additional funds to the market
     * First addition of funds will activate the market
     * @param fundsToAdd amount to add to current funds
     * @return true if funds were added successfully
     */
    public boolean addFunds(Double fundsToAdd) {
        if (fundsToAdd != null && fundsToAdd > 0) {
            this.funds = (this.funds == null ? 0 : this.funds) + fundsToAdd;
            if (!this.marketActivated) {
                this.marketActivated = true; // Activate market on first funds addition
            }
            return true;
        }
        return false;
    }

}
