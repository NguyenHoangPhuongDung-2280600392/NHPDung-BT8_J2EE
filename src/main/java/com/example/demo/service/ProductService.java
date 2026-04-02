package com.example.demo.service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll();
        products.forEach(this::normalizeProductImage);
        return products;
    }

    public List<Product> searchProductsByName(String keyword) {
        List<Product> products;
        if (keyword == null || keyword.trim().isEmpty()) {
            products = productRepository.findAll();
        } else {
            products = productRepository.findByNameContainingIgnoreCase(keyword.trim());
        }
        products.forEach(this::normalizeProductImage);
        return products;
    }

    public Page<Product> getProductsPage(String keyword, Integer categoryId, int page, String sortDirection) {
        Sort sort = "desc".equalsIgnoreCase(sortDirection)
                ? Sort.by("price").descending().and(Sort.by("id").descending())
                : Sort.by("price").ascending().and(Sort.by("id").ascending());

        PageRequest pageable = PageRequest.of(Math.max(page, 0), 5, sort);
        String normalizedKeyword = keyword == null ? "" : keyword.trim();

        Page<Product> productPage = productRepository.searchProducts(normalizedKeyword, categoryId, pageable);
        productPage.getContent().forEach(this::normalizeProductImage);
        return productPage;
    }

    public void saveProduct(Product product) {
        product.setImage(normalizeImageUrl(product.getImage()));
        productRepository.save(product);
    }

    private void normalizeProductImage(Product product) {
        if (product != null) {
            product.setImage(normalizeImageUrl(product.getImage()));
        }
    }

    private String normalizeImageUrl(String image) {
        if (image == null || image.trim().isEmpty()) {
            return "/images/products/no-image.svg";
        }

        String normalized = image.trim().replace("\\", "/");
        if (normalized.startsWith("http://")
                || normalized.startsWith("https://")
                || normalized.startsWith("/")
                || normalized.startsWith("data:image/")) {
            return normalized;
        }

        return "/images/products/no-image.svg";
    }

    public Product getProductById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        normalizeProductImage(product);
        return product;
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}