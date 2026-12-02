package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    public static final int LOW_STOCK_LIMIT = 10;

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAllByOrderByAddedAtDesc();
    }

    public List<Product> search(String q) {
        if (q == null || q.isBlank()) return findAll();
        return repository.search(q.trim());
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public boolean numberExists(String productNumber) {
        return repository.existsByProductNumberIgnoreCase(productNumber.trim());
    }

    public Product save(Product product) {
        product.setProductNumber(product.getProductNumber().trim());
        product.setProductName(product.getProductName().trim());
        return repository.save(product);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public long countProducts() {
        return repository.count();
    }

    public long totalUnits() {
        return repository.findAll().stream().mapToLong(Product::getQuantity).sum();
    }

    public long lowStockCount() {
        return repository.findAll().stream().filter(p -> p.getQuantity() < LOW_STOCK_LIMIT).count();
    }

    public BigDecimal totalValue() {
        return repository.findAll().stream().map(Product::getTotalValue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
