package com.partner_in_trade.trade.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.partner_in_trade.trade.entities.Market;
import com.partner_in_trade.trade.repository.MarketRepository;

@Service
public class MarketService {

    @Autowired
    private MarketRepository marketRepository;

    /**
     * Create a new market with initial state
     */
    @Transactional
    public Market createMarket(String name, Long userId) {
        // Check if market name already exists for this user
        if (marketRepository.existsByNameAndUserId(name, userId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Market with this name already exists for the user");
        }

        Market market = new Market(name, userId);
        return marketRepository.save(market);
    }

    /**
     * Add funds to a market and activate it
     */
    @Transactional
    public Market addFundsAndSetCurrency(Long marketId, Double funds, String currency) {
        // Find existing market
        Market market = marketRepository.findById(marketId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Market not found"));

        // Add funds and check if operation was successful
        if (!market.addFunds(funds)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Invalid funds amount");
        }

        market.setCurrency(currency);

        // Since we're in a @Transactional method, changes will be automatically persisted
        // No need for explicit save, but we can use saveAndFlush to immediately sync with DB
        return marketRepository.saveAndFlush(market);
    }

    /**
     * Add funds to an existing market without changing its currency
     * @param marketId ID of the market to add funds to
     * @param funds amount of funds to add
     * @return updated Market entity
     * @throws ResponseStatusException if market not found or invalid funds amount
     */
    @Transactional
    public Market addFunds(Long marketId, Double funds) {
        Market market = marketRepository.findById(marketId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Market not found"));

        if (!market.addFunds(funds)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Invalid funds amount");
        }

        return marketRepository.saveAndFlush(market);
    }

    /**
     * Get all markets for a user
     */
    public List<Market> getAllMarkets(Long userId) {
        return marketRepository.findByUserId(userId);
    }

    /**
     * Get only active markets for a user
     */
    public List<Market> getActiveMarkets(Long userId) {
        return marketRepository.findByUserIdAndMarketActivatedTrue(userId);
    }

    /**
     * Get market statistics for a user
     */
    public List<Market> getMarketStatistics(Long userId) {
        return marketRepository.findMarketsWithStatsByUserId(userId);
    }

    /**
     * Get total funds across all markets for a user
     */
    public Long getTotalFunds(Long userId) {
        return marketRepository.getTotalFundsByUserId(userId);
    }

    /**
     * Get profitable markets for a user
     */
    public List<Market> getProfitableMarkets(Long userId) {
        return marketRepository.findProfitableMarkets(userId);
    }

    /**
     * Get markets with win rate above specified percentage
     */
    public List<Market> getMarketsByWinRate(Long userId, Double winRate) {
        return marketRepository.findMarketsAboveWinRate(userId, winRate);
    }
}
