package com.ecom.product.repository;

import com.ecom.product.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies the atomic stock queries against a real PostgreSQL (needs Docker running). */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    ProductRepository repository;

    private Product saveProduct(int stock) {
        Product p = new Product();
        p.setName("Test product");
        p.setDescription("Searchable description");
        p.setPrice(new BigDecimal("10.00"));
        p.setStockQuantity(stock);
        return repository.saveAndFlush(p);
    }

    @Test
    void reserveStock_decrementsWhenEnoughStock() {
        Product p = saveProduct(5);

        int updated = repository.reserveStock(p.getId(), 3);

        assertThat(updated).isEqualTo(1);
        assertThat(repository.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(2);
    }

    @Test
    void reserveStock_neverGoesNegative() {
        Product p = saveProduct(2);

        int updated = repository.reserveStock(p.getId(), 3);

        assertThat(updated).isZero();
        assertThat(repository.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(2);
    }

    @Test
    void releaseStock_restoresQuantity() {
        Product p = saveProduct(2);

        repository.releaseStock(p.getId(), 4);

        assertThat(repository.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(6);
    }

    @Test
    void search_matchesNameOrDescriptionIgnoringCase() {
        saveProduct(1);

        assertThat(repository.search("SEARCHABLE")).hasSize(1);
        assertThat(repository.search("nomatch")).isEmpty();
    }
}
