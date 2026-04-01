package com.jwjang.order.application.service;

public record OrderLineRequest(Long skuId, int quantity) {}
