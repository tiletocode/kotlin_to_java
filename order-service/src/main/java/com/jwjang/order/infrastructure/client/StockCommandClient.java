package com.jwjang.order.infrastructure.client;

public interface StockCommandClient {

    void deductStock(Long skuId, int quantity);

    void restoreStock(Long skuId, int quantity);
}
