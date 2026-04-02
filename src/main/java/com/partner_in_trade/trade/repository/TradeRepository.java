package com.partner_in_trade.trade.repository;

import com.partner_in_trade.trade.entities.Trade;
import com.partner_in_trade.trade.enums.TradeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TradeRepository extends JpaRepository<Trade, String> {
    // Find trades by user ID
    List<Trade> findByUserId(Long userId);
    
    // Find trades by market ID
    List<Trade> findByMarketId(Long marketId);
    
    // Find trades by market ID and status
    List<Trade> findByMarketIdAndStatus(Long marketId, TradeStatus status);
    
    // Find trade by ID and user ID (for security)
    Optional<Trade> findByIdAndUserId(String id, Long userId);
    
    // Find trades by market ID and date range
    List<Trade> findByMarketIdAndCreatedAtBetween(Long marketId, java.sql.Timestamp startDate, java.sql.Timestamp endDate);
    
    // Find open trades for a user
    List<Trade> findByUserIdAndStatus(Long userId, TradeStatus status);
    
    // Count trades by market ID
    Long countByMarketId(Long marketId);
    
    // Find trades by market ID ordered by creation date
    List<Trade> findByMarketIdOrderByCreatedAtDesc(Long marketId);
}
