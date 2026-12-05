package com.ecom.order.client;

import com.ecom.order.dto.ProductDto;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class ProductClientFallbackFactory implements FallbackFactory<ProductClient> {

    @Override
    public ProductClient create(Throwable cause) {
        return new ProductClient() {
            @Override
            public ProductDto getProduct(Long id) {
                throw RemoteErrors.translate(cause, "product " + id);
            }

            @Override
            public void reserveStock(Long id, int quantity) {
                throw RemoteErrors.translate(cause, "product " + id);
            }

            @Override
            public void releaseStock(Long id, int quantity) {
                throw RemoteErrors.translate(cause, "product " + id);
            }
        };
    }
}
