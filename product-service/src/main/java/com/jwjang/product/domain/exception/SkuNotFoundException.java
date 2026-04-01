package com.jwjang.product.domain.exception;

public class SkuNotFoundException extends RuntimeException {
    public SkuNotFoundException(Long id) {
        super("SKU를 찾을 수 없습니다. id=" + id);
    }
}
