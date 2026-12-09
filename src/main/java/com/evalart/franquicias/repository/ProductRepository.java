package com.evalart.franquicias.repository;

import com.evalart.franquicias.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            join fetch p.branch b
            where b.franchise.id = :franchiseId
              and p.stock = (
                  select max(other.stock) from Product other
                  where other.branch.id = b.id
              )
            order by b.id, p.id
            """)
    List<Product> findHighestStockByFranchiseId(@Param("franchiseId") Long franchiseId);
}
