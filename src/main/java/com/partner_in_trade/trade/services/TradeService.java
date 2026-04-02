package com.partner_in_trade.trade.services;

import com.partner_in_trade.trade.entities.Trade;
import com.partner_in_trade.trade.enums.TradeStatus;
import com.partner_in_trade.trade.repository.TradeRepository;
import com.partner_in_trade.trade.repository.MarketRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TradeService {
    
    private final TradeRepository tradeRepository;
    private final MarketRepository marketRepository;

    @Autowired
    public TradeService(TradeRepository tradeRepository, MarketRepository marketRepository) {
        this.tradeRepository = tradeRepository;
        this.marketRepository = marketRepository;
    }

    /**
     * Create a new trade
     * @param trade the trade to create (must include marketId)
     * @return the created trade
     */
    public Trade createTrade(Trade trade) {
        // Verify market exists
        if (!marketRepository.existsById(trade.getMarketId())) {
            throw new EntityNotFoundException("Market not found with id: " + trade.getMarketId());
        }
        
        return tradeRepository.save(trade);
    }

    /**
     * Get a trade by its ID
     * @param tradeId the trade ID
     * @return the trade if found
     */
    public Trade getTradeById(String tradeId) {
        return tradeRepository.findById(tradeId)
            .orElseThrow(() -> new EntityNotFoundException("Trade not found with id: " + tradeId));
    }

    /**
     * Get all trades for a market
     * @param marketId the market ID
     * @return list of trades
     */
    public List<Trade> getTradesByMarketId(Long marketId) {
        return tradeRepository.findByMarketId(marketId);
    }

    /**
     * Update a trade
     * @param tradeId the trade ID
     * @param tradeDetails updated trade details
     * @return the updated trade
     */
    public Trade updateTrade(String tradeId, Trade tradeDetails) {
        Trade existingTrade = getTradeById(tradeId);
        // Verify market hasn't changed
        if (!existingTrade.getMarketId().equals(tradeDetails.getMarketId())) {
            throw new IllegalArgumentException("Cannot change trade's market");
        }
        
        // Update mutable fields
        existingTrade.setSymbol(tradeDetails.getSymbol());
        existingTrade.setEntryPrice(tradeDetails.getEntryPrice());
        existingTrade.setStopLoss(tradeDetails.getStopLoss());
        existingTrade.setTakeProfit(tradeDetails.getTakeProfit());
        existingTrade.setNotes(tradeDetails.getNotes());
        existingTrade.setConfidenceLevel(tradeDetails.getConfidenceLevel());
        
        // Update screenshots
        if (tradeDetails.getScreenshot() != null) {
            existingTrade.setScreenshot(tradeDetails.getScreenshot());
        }
        
        return tradeRepository.save(existingTrade);
    }

    /**
     * Close a trade
     * @param tradeId the trade ID
     * @param exitPrice the exit price
     * @param exitType the exit type (TP, SL, Manual)
     * @return the closed trade
     */


    /**
     * Delete a trade
     * @param tradeId the trade ID
     */
    public void deleteTrade(String tradeId) {
        if (!tradeRepository.existsById(tradeId)) {
            throw new EntityNotFoundException("Trade not found with id: " + tradeId);
        }
        tradeRepository.deleteById(tradeId);
    }

    /**
     * Get trades by market ID and status
     * @param marketId the market ID
     * @param status the trade status
     * @return list of trades
     */
    public List<Trade> getTradesByMarketIdAndStatus(Long marketId, TradeStatus status) {
        return tradeRepository.findByMarketIdAndStatus(marketId, status);
    }
}
