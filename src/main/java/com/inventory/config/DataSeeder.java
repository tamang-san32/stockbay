package com.inventory.config;

import com.inventory.entity.Product;
import com.inventory.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Adds a few sample items the first time the app runs, so the screens are not empty. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        add("P-1001", "Wireless Mouse", "Electronics", 42, "18.50");
        add("P-1002", "USB-C Cable 1m", "Electronics", 8, "6.99");
        add("P-1003", "A4 Copy Paper (500 sheets)", "Stationery", 120, "5.25");
        add("P-1004", "Whiteboard Marker", "Stationery", 5, "1.40");
        add("P-1005", "Office Chair", "Furniture", 14, "89.00");
    }

    private void add(String number, String name, String category, int qty, String price) {
        Product p = new Product();
        p.setProductNumber(number);
        p.setProductName(name);
        p.setCategory(category);
        p.setQuantity(qty);
        p.setPrice(new BigDecimal(price));
        repository.save(p);
    }
}
