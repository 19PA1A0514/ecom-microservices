package com.ecom.order.controller;

import com.ecom.order.dto.AddToCartRequest;
import com.ecom.order.dto.CartResponse;
import com.ecom.order.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The caller is identified by the X-User-ID header (kept simple on purpose; see README for JWT as next step). */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartResponse> addItem(@RequestHeader("X-User-ID") Long userId,
                                                @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.addItem(userId, request));
    }

    @GetMapping
    public CartResponse getCart(@RequestHeader("X-User-ID") Long userId) {
        return cartService.getCart(userId);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeItem(@RequestHeader("X-User-ID") Long userId,
                                           @PathVariable Long productId) {
        cartService.removeItem(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@RequestHeader("X-User-ID") Long userId) {
        cartService.clear(userId);
        return ResponseEntity.noContent().build();
    }
}
