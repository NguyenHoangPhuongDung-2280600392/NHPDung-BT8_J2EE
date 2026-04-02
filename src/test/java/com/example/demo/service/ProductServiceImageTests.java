package com.example.demo.service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProductServiceImageTests {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldReplaceInvalidLocalPathWithPlaceholderImage() {
        Product product = new Product();
        product.setImage("C:\\temp\\abc.jpg");

        productService.saveProduct(product);

        assertThat(product.getImage()).isEqualTo("https://via.placeholder.com/150?text=No+Image");
        verify(productRepository).save(product);
    }
}
