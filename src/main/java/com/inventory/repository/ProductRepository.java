package com.inventory.repository;

import com.inventory.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByProductNumberIgnoreCase(String productNumber);

    @Query("select p from Product p where lower(p.productNumber) like lower(concat('%', :q, '%')) "
         + "or lower(p.productName) like lower(concat('%', :q, '%')) "
         + "or lower(coalesce(p.category, '')) like lower(concat('%', :q, '%')) "
         + "order by p.addedAt desc")
    List<Product> search(@Param("q") String q);

    List<Product> findAllByOrderByAddedAtDesc();
}
