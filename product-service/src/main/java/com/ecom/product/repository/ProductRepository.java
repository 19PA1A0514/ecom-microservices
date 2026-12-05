package com.ecom.product.repository;

import com.ecom.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    Optional<Product> findByIdAndActiveTrue(Long id);

    @Query("""
            select p from Product p
            where p.active = true
              and (lower(p.name) like lower(concat('%', :keyword, '%'))
                   or lower(p.description) like lower(concat('%', :keyword, '%')))
            """)
    List<Product> search(@Param("keyword") String keyword);

    /**
     * Atomic stock decrement. The WHERE clause guarantees stock never goes negative,
     * even with concurrent orders, without needing explicit locks.
     * Returns the number of rows updated (0 = not enough stock or product inactive).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Product p set p.stockQuantity = p.stockQuantity - :qty
            where p.id = :id and p.active = true and p.stockQuantity >= :qty
            """)
    int reserveStock(@Param("id") Long id, @Param("qty") int qty);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Product p set p.stockQuantity = p.stockQuantity + :qty where p.id = :id")
    int releaseStock(@Param("id") Long id, @Param("qty") int qty);
}
