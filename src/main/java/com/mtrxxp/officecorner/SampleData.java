package com.mtrxxp.officecorner;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills an empty database so that the application has something to show. */
@Component
@ConditionalOnProperty("app.sample-data")
public class SampleData implements ApplicationRunner {

    private final ProductRepository repository;

    public SampleData(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                product("Office Chair", "Ergonomic chair with lumbar support", "899.00", 4),
                product("Standing Desk", "Electric height adjustment, 140 x 70 cm", "1499.00", 3),
                product("Desk Lamp", "Dimmable LED lamp", "79.90", 15),
                product("Bookshelf", "Five oak shelves", "420.00", 0)));
    }

    private static Product product(String name, String description, String price, int quantity) {
        return new Product(new ProductRequest(name, description, new BigDecimal(price), "PLN", quantity));
    }
}
