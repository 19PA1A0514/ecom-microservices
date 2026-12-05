package com.ecom.product.service;

import com.ecom.product.dto.ProductRequest;
import com.ecom.product.dto.ProductResponse;
import com.ecom.product.entity.Product;
import com.ecom.product.exception.ApiException;
import com.ecom.product.mapper.ProductMapper;
import com.ecom.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findByActiveTrue().stream().map(ProductMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductMapper.toResponse(getActiveOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return productRepository.search(keyword.trim()).stream().map(ProductMapper::toResponse).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        ProductMapper.apply(product, request);
        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getActiveOrThrow(id);
        ProductMapper.apply(product, request);
        return ProductMapper.toResponse(productRepository.save(product));
    }

    /** Soft delete. */
    @Transactional
    public void delete(Long id) {
        Product product = getActiveOrThrow(id);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public void reserveStock(Long id, int quantity) {
        requirePositive(quantity);
        getActiveOrThrow(id);
        if (productRepository.reserveStock(id, quantity) == 0) {
            throw ApiException.conflict("Insufficient stock for product " + id);
        }
    }

    @Transactional
    public void releaseStock(Long id, int quantity) {
        requirePositive(quantity);
        if (productRepository.releaseStock(id, quantity) == 0) {
            throw ApiException.notFound("Product not found: " + id);
        }
    }

    private Product getActiveOrThrow(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + id));
    }

    private void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw ApiException.badRequest("Quantity must be greater than zero");
        }
    }
}
