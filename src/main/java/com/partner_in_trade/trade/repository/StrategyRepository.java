package com.partner_in_trade.trade.repository;

import com.partner_in_trade.trade.entities.Strategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StrategyRepository extends JpaRepository<Strategy, Long> {
    
    /**
     * Find all strategies by user ID with pagination
     * @param userId the user ID to search for
     * @param pageable pagination information
     * @return Page of strategies belonging to the user
     */
    Page<Strategy> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find all strategies by user ID (non-paginated version for backward compatibility)
     * @param userId the user ID to search for
     * @return List of strategies belonging to the user
     */
    List<Strategy> findByUserId(Long userId);
    
    /**
     * Find strategy by name and user ID
     * @param name the strategy name
     * @param userId the user ID
     * @return Optional containing the strategy if found
     */
    Optional<Strategy> findByNameAndUserId(String name, Long userId);
    
    /**
     * Find strategies by type with pagination
     * @param type the strategy type
     * @param pageable pagination information
     * @return Page of strategies of the specified type
     */
    Page<Strategy> findByType(String type, Pageable pageable);
    
    /**
     * Find strategies by type (non-paginated version)
     * @param type the strategy type
     * @return List of strategies of the specified type
     */
    List<Strategy> findByType(String type);
    
    /**
     * Find strategies by timeframe with pagination
     * @param timeframe the timeframe
     * @param pageable pagination information
     * @return Page of strategies with the specified timeframe
     */
    Page<Strategy> findByTimeframe(String timeframe, Pageable pageable);
    
    /**
     * Find strategies by timeframe (non-paginated version)
     * @param timeframe the timeframe
     * @return List of strategies with the specified timeframe
     */
    List<Strategy> findByTimeframe(String timeframe);
    
    /**
     * Find strategies by tag with pagination
     * @param tag the tag to search for
     * @param pageable pagination information
     * @return Page of strategies containing the specified tag
     */
    @Query("SELECT s FROM Strategy s JOIN s.tags t WHERE t = :tag")
    Page<Strategy> findByTag(@Param("tag") String tag, Pageable pageable);
    
    /**
     * Find strategies by tag (non-paginated version)
     * @param tag the tag to search for
     * @return List of strategies containing the specified tag
     */
    @Query("SELECT s FROM Strategy s JOIN s.tags t WHERE t = :tag")
    List<Strategy> findByTag(@Param("tag") String tag);
    
    /**
     * Count strategies by user ID
     * @param userId the user ID
     * @return Number of strategies belonging to the user
     */
    long countByUserId(Long userId);
}
