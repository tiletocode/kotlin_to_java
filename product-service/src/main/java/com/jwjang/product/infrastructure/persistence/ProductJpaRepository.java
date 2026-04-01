package com.jwjang.product.infrastructure.persistence;

import com.jwjang.product.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductJpaRepository extends JpaRepository<Product, Long> {
    Page<Product> findAllByIsOnSaleTrue(Pageable pageable);
}
