package com.evalart.franquicias.repository;

import com.evalart.franquicias.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
