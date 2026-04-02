package com.example.demo.service;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;

class CartServiceTests {

    private final CartService cartService = new CartService();

    @Test
    void shouldStoreCartInSessionAndIncreaseQuantity() {
        HttpSession session = new MockHttpSession();

        Category category = new Category();
        category.setId(1);
        category.setName("Electronics");

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(2000);
        product.setImage("laptop.jpg");
        product.setCategory(category);

        cartService.addToCart(session, product, 2);
        cartService.addToCart(session, product, 1);

        assertThat(cartService.getCartItems(session)).hasSize(1);
        assertThat(cartService.getCartItems(session).get(0).getQuantity()).isEqualTo(3);
        assertThat(cartService.getTotalQuantity(session)).isEqualTo(3);
        assertThat(cartService.getTotalAmount(session)).isEqualTo(6000L);
    }
}
