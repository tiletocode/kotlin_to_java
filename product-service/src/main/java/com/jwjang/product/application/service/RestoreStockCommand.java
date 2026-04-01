package com.jwjang.product.application.service;

public record RestoreStockCommand(Long skuId, int quantity) {}
