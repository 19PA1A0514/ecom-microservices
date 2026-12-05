package com.ecom.order.dto;

import java.math.BigDecimal;

/** The subset of product-service's response that order-service needs. */
public record ProductDto(Long id, String name, BigDecimal price, int stockQuantity) {
}
