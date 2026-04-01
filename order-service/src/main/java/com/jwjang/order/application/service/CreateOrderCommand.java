package com.jwjang.order.application.service;

import java.util.List;

public record CreateOrderCommand(Long memberId, String shippingAddress, List<OrderLineRequest> orderLineRequests) {}
