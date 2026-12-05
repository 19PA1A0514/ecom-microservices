package com.ecom.order.client;

import com.ecom.order.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", fallbackFactory = ProductClientFallbackFactory.class)
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductDto getProduct(@PathVariable("id") Long id);

    @PostMapping("/api/products/{id}/reserve")
    void reserveStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

    @PostMapping("/api/products/{id}/release")
    void releaseStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}
