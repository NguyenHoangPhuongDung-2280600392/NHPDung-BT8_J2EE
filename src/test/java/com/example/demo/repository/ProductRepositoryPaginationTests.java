package com.example.demo.repository;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductRepositoryPaginationTests {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldFilterByCategoryAndSortByPriceAscending() {
        Category electronics = new Category();
        electronics.setName("Electronics");
        electronics = categoryRepository.save(electronics);

        Category books = new Category();
        books.setName("Books");
        books = categoryRepository.save(books);

        saveProduct("Phone", 900, electronics);
        saveProduct("Laptop", 1500, electronics);
        saveProduct("Mouse", 200, electronics);
        saveProduct("Java Book", 120, books);

        Page<Product> page = productRepository.searchProducts(
                "",
                electronics.getId(),
                PageRequest.of(0, 5, Sort.by("price").ascending())
        );

        assertThat(page.getContent())
                .extracting(Product::getName)
                .containsExactly("Mouse", "Phone", "Laptop");
    }

    private void saveProduct(String name, long price, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setImage(name + ".jpg");
        product.setCategory(category);
        productRepository.save(product);
    }
}
