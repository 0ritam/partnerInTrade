package com.partner_in_trade.trade.services;

import com.partner_in_trade.trade.entities.Strategy;
import com.partner_in_trade.trade.repository.StrategyRepository;
import com.partner_in_trade.trade.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StrategyService {
    
    private static final int DEFAULT_PAGE_SIZE = 20;
    
    private final StrategyRepository strategyRepository;
    private final UserRepository userRepository;

    @Autowired
    public StrategyService(StrategyRepository strategyRepository, UserRepository userRepository) {
        this.strategyRepository = strategyRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a new strategy
     * @param strategy the strategy to create
     * @return the created strategy
     */
    public Strategy createStrategy(Strategy strategy) {
        // Verify user exists
        if (!userRepository.existsById(strategy.getUserId())) {
            throw new EntityNotFoundException("User not found with id: " + strategy.getUserId());
        }
        
        return strategyRepository.save(strategy);
    }

    /**
     * Get a strategy by its ID
     * @param strategyId the strategy ID
     * @return the strategy if found
     */
    public Strategy getStrategyById(Long strategyId) {
        return strategyRepository.findById(strategyId)
            .orElseThrow(() -> new EntityNotFoundException("Strategy not found with id: " + strategyId));
    }

    /**
     * Get all strategies for a specific user with pagination
     * @param userId the user ID
     * @param page the page number (0-based)
     * @param size the page size (optional, defaults to 20)
     * @return page of strategies belonging to the user
     */
    public Page<Strategy> getStrategiesByUserId(Long userId, int page, Integer size) {
        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found with id: " + userId);
        }
        
        int pageSize = size != null ? size : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return strategyRepository.findByUserId(userId, pageable);
    }

    /**
     * Get all strategies with pagination
     * @param page the page number (0-based)
     * @param size the page size (optional, defaults to 20)
     * @return page of all strategies
     */
    public Page<Strategy> getAllStrategies(int page, Integer size) {
        int pageSize = size != null ? size : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return strategyRepository.findAll(pageable);
    }

    /**
     * Get strategies by type with pagination
     * @param type the strategy type
     * @param page the page number (0-based)
     * @param size the page size (optional, defaults to 20)
     * @return page of strategies with the specified type
     */
    public Page<Strategy> getStrategiesByType(String type, int page, Integer size) {
        int pageSize = size != null ? size : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return strategyRepository.findByType(type, pageable);
    }

    /**
     * Get strategies by timeframe with pagination
     * @param timeframe the timeframe
     * @param page the page number (0-based)
     * @param size the page size (optional, defaults to 20)
     * @return page of strategies with the specified timeframe
     */
    public Page<Strategy> getStrategiesByTimeframe(String timeframe, int page, Integer size) {
        int pageSize = size != null ? size : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return strategyRepository.findByTimeframe(timeframe, pageable);
    }

    /**
     * Get strategies by tag with pagination
     * @param tag the tag to search for
     * @param page the page number (0-based)
     * @param size the page size (optional, defaults to 20)
     * @return page of strategies containing the specified tag
     */
    public Page<Strategy> getStrategiesByTag(String tag, int page, Integer size) {
        int pageSize = size != null ? size : DEFAULT_PAGE_SIZE;
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return strategyRepository.findByTag(tag, pageable);
    }

    /**
     * Update an existing strategy
     * @param strategyId the ID of the strategy to update
     * @param updatedStrategy the updated strategy data
     * @return the updated strategy
     */
    public Strategy updateStrategy(Long strategyId, Strategy updatedStrategy) {
        Strategy existingStrategy = getStrategyById(strategyId);
        
        // Update only editable fields (excluding trade statistics)
        existingStrategy.setName(updatedStrategy.getName());
        existingStrategy.setType(updatedStrategy.getType());
        existingStrategy.setImageUrl(updatedStrategy.getImageUrl());
        existingStrategy.setDescription(updatedStrategy.getDescription());
        existingStrategy.setTimeframe(updatedStrategy.getTimeframe());
        existingStrategy.setTags(updatedStrategy.getTags());
        
        return strategyRepository.save(existingStrategy);
    }

    /**
     * Update trade statistics for a strategy
     * @param strategyId the ID of the strategy to update
     * @param tradesWon number of won trades
     * @param tradesLost number of lost trades
     * @return the updated strategy with recalculated accuracy
     */
    public Strategy updateTradeStatistics(Long strategyId, int tradesWon, int tradesLost) {
        Strategy strategy = getStrategyById(strategyId);
        strategy.updateTradeStatistics(tradesWon, tradesLost);
        return strategyRepository.save(strategy);
    }

    /**
     * Increment trade statistics when a trade is completed
     * @param strategyId the ID of the strategy
     * @param isWon whether the trade was won or lost
     * @return the updated strategy
     */
    public Strategy recordTradeResult(Long strategyId, boolean isWon) {
        Strategy strategy = getStrategyById(strategyId);
        
        if (isWon) {
            strategy.updateTradeStatistics(strategy.getTradesWon() + 1, strategy.getTradesLost());
        } else {
            strategy.updateTradeStatistics(strategy.getTradesWon(), strategy.getTradesLost() + 1);
        }
        
        return strategyRepository.save(strategy);
    }

    /**
     * Delete a strategy by ID
     * @param strategyId the ID of the strategy to delete
     */
    public void deleteStrategy(Long strategyId) {
        if (!strategyRepository.existsById(strategyId)) {
            throw new EntityNotFoundException("Strategy not found with id: " + strategyId);
        }
        
        strategyRepository.deleteById(strategyId);
    }

    /**
     * Count strategies by user ID
     * @param userId the user ID
     * @return number of strategies belonging to the user
     */
    public long countStrategiesByUserId(Long userId) {
        return strategyRepository.countByUserId(userId);
    }
}
