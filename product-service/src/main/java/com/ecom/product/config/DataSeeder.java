package com.ecom.product.config;

import com.ecom.product.entity.Product;
import com.ecom.product.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/** Inserts a few demo products on first start so the API is usable immediately. */
@Configuration
@Slf4j
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(product("Wireless Mouse", "Ergonomic 2.4GHz wireless mouse", "799.00", 50, "Electronics"));
            repository.save(product("Mechanical Keyboard", "Hot-swappable RGB mechanical keyboard", "3499.00", 25, "Electronics"));
            repository.save(product("USB-C Hub", "7-in-1 USB-C hub with HDMI", "1599.00", 40, "Electronics"));
            repository.save(product("Laptop Stand", "Adjustable aluminium laptop stand", "999.00", 60, "Accessories"));
            repository.save(product("Notebook", "A5 dotted hardcover notebook", "249.00", 200, "Stationery"));
            log.info("Seeded {} demo products", repository.count());
        };
    }

    private Product product(String name, String description, String price, int stock, String category) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setStockQuantity(stock);
        p.setCategory(category);
        return p;
    }
}
