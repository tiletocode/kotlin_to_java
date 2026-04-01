package com.jwjang.product.domain.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long skuId, int requested, int available) {
        super("재고가 부족합니다. skuId=" + skuId + ", 요청=" + requested + ", 현재=" + available);
    }
}
