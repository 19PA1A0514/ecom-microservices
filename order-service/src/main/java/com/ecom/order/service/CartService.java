package com.ecom.order.service;

import com.ecom.order.client.ProductClient;
import com.ecom.order.client.UserClient;
import com.ecom.order.dto.AddToCartRequest;
import com.ecom.order.dto.CartItemResponse;
import com.ecom.order.dto.CartResponse;
import com.ecom.order.dto.ProductDto;
import com.ecom.order.entity.CartItem;
import com.ecom.order.exception.ApiException;
import com.ecom.order.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserClient userClient;
    private final ProductClient productClient;

    @Transactional
    public CartResponse addItem(Long userId, AddToCartRequest request) {
        userClient.getUser(userId); // 404 if the user does not exist
        ProductDto product = productClient.getProduct(request.productId());

        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, request.productId())
                .orElseGet(() -> new CartItem(null, userId, request.productId(), 0));

        int newQuantity = item.getQuantity() + request.quantity();
        if (newQuantity > product.stockQuantity()) {
            throw ApiException.conflict("Only " + product.stockQuantity() + " units of '" + product.name() + "' in stock");
        }
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
        return getCart(userId);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        List<CartItemResponse> items = cartItemRepository.findByUserId(userId).stream()
                .map(ci -> {
                    ProductDto p = productClient.getProduct(ci.getProductId());
                    BigDecimal lineTotal = p.price().multiply(BigDecimal.valueOf(ci.getQuantity()));
                    return new CartItemResponse(p.id(), p.name(), p.price(), ci.getQuantity(), lineTotal);
                })
                .toList();
        BigDecimal total = items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(userId, items, total);
    }

    @Transactional
    public void removeItem(Long userId, Long productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Transactional
    public void clear(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
