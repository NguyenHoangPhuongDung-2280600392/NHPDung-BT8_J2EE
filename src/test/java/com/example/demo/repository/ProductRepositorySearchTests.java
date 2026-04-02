package com.example.demo.repository;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductRepositorySearchTests {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldFindProductsByNameContainingKeywordIgnoreCase() {
        Category category = new Category();
        category.setName("Electronics");
        category = categoryRepository.save(category);

        Product laptop = new Product();
        laptop.setName("Laptop Gaming");
        laptop.setPrice(2000);
        laptop.setImage("laptop.jpg");
        laptop.setCategory(category);
        productRepository.save(laptop);

        Product phone = new Product();
        phone.setName("Smart Phone");
        phone.setPrice(1000);
        phone.setImage("phone.jpg");
        phone.setCategory(category);
        productRepository.save(phone);

        List<Product> results = productRepository.findByNameContainingIgnoreCase("lap");

        assertThat(results)
                .extracting(Product::getName)
                .containsExactly("Laptop Gaming");
    }
}
