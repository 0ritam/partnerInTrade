package com.partner_in_trade.trade.dto;

import java.util.List;

public class PaginatedStrategyResponse {
    
    private List<?> strategies;
    private PageableInfo pageable;
    
    public PaginatedStrategyResponse() {}
    
    public PaginatedStrategyResponse(List<?> strategies, PageableInfo pageable) {
        this.strategies = strategies;
        this.pageable = pageable;
    }
    
    public List<?> getStrategies() {
        return strategies;
    }
    
    public void setStrategies(List<?> strategies) {
        this.strategies = strategies;
    }
    
    public PageableInfo getPageable() {
        return pageable;
    }
    
    public void setPageable(PageableInfo pageable) {
        this.pageable = pageable;
    }
    
    public static class PageableInfo {
        private int pageNumber;
        private int pageSize;
        private long total;
        
        public PageableInfo() {}
        
        public PageableInfo(int pageNumber, int pageSize, long total) {
            this.pageNumber = pageNumber;
            this.pageSize = pageSize;
            this.total = total;
        }
        
        public int getPageNumber() {
            return pageNumber;
        }
        
        public void setPageNumber(int pageNumber) {
            this.pageNumber = pageNumber;
        }
        
        public int getPageSize() {
            return pageSize;
        }
        
        public void setPageSize(int pageSize) {
            this.pageSize = pageSize;
        }
        
        public long getTotal() {
            return total;
        }
        
        public void setTotal(long total) {
            this.total = total;
        }
    }
}
