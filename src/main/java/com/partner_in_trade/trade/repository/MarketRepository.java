package com.partner_in_trade.trade.repository;

import java.util.List;
import java.util.Optional;
import com.partner_in_trade.trade.entities.Market;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketRepository extends JpaRepository<Market, Long> {
    
    /**
     * Find all markets belonging to a specific user
     * @param userId the user's ID
     * @return list of markets
     */
    List<Market> findByUserId(Long userId);
    
    /**
     * Find all active markets (where funds have been added) for a user
     * @param userId the user's ID
     * @return list of active markets
     */
    List<Market> findByUserIdAndMarketActivatedTrue(Long userId);
    
    /**
     * Find a specific market by name and user ID
     * @param name market name
     * @param userId the user's ID
     * @return Optional containing the market if found
     */
    Optional<Market> findByNameAndUserId(String name, Long userId);
    
    /**
     * Check if a market name is already taken by a user
     * @param name market name
     * @param userId the user's ID
     * @return true if market name exists for the user
     */
    boolean existsByNameAndUserId(String name, Long userId);
    
    /**
     * Get market statistics for a user
     * @param userId the user's ID
     * @return list of markets with their statistics
     */
    @Query("SELECT m FROM Market m WHERE m.userId = :userId AND m.marketActivated = true " +
           "ORDER BY m.profitFactor DESC")
    List<Market> findMarketsWithStatsByUserId(@Param("userId") Long userId);
    
    /**
     * Find markets with positive profit factor for a user
     * @param userId the user's ID
     * @return list of profitable markets
     */
    @Query("SELECT m FROM Market m WHERE m.userId = :userId " +
           "AND m.profitFactor > 1.0 AND m.marketActivated = true " +
           "ORDER BY m.profitFactor DESC")
    List<Market> findProfitableMarkets(@Param("userId") Long userId);
    
    /**
     * Get total funds across all markets for a user
     * @param userId the user's ID
     * @return total funds
     */
    @Query("SELECT SUM(m.funds) FROM Market m WHERE m.userId = :userId")
    Long getTotalFundsByUserId(@Param("userId") Long userId);
    
    /**
     * Find markets with win rate above specified percentage
     * @param userId the user's ID
     * @param winRate minimum win rate percentage
     * @return list of markets meeting the criteria
     */
    @Query("SELECT m FROM Market m WHERE m.userId = :userId " +
           "AND m.winRate >= :winRate AND m.marketActivated = true " +
           "ORDER BY m.winRate DESC")
    List<Market> findMarketsAboveWinRate(
        @Param("userId") Long userId, 
        @Param("winRate") Double winRate
    );
    
    /**
     * Get market performance summary for a user
     * @param userId the user's ID
     * @return list of markets with basic performance metrics
     */
    @Query("SELECT NEW map(m.name as name, m.winRate as winRate, " +
           "m.profitFactor as profitFactor, m.numberOfTrades as trades) " +
           "FROM Market m WHERE m.userId = :userId AND m.marketActivated = true " +
           "ORDER BY m.profitFactor DESC")
    List<Object[]> getMarketPerformanceSummary(@Param("userId") Long userId);
}
