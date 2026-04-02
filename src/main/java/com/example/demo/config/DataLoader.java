package com.example.demo.config;

import com.example.demo.model.Account;
import com.example.demo.model.Category;
import com.example.demo.model.Product;
import com.example.demo.model.Role;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner loadData(AccountRepository accountRepository,
                                      RoleRepository roleRepository,
                                      CategoryRepository categoryRepository,
                                      ProductRepository productRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            if (roleRepository.count() == 0) {
                Role adminRole = new Role();
                adminRole.setName("ROLE_ADMIN");
                roleRepository.save(adminRole);

                Role userRole = new Role();
                userRole.setName("ROLE_USER");
                roleRepository.save(userRole);
            }

            if (accountRepository.count() == 0) {
                Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                        .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not found"));
                Role userRole = roleRepository.findByName("ROLE_USER")
                        .orElseThrow(() -> new IllegalStateException("ROLE_USER not found"));

                Account adminAccount = new Account();
                adminAccount.setLogin_name("admin");
                adminAccount.setPassword(passwordEncoder.encode("admin123"));
                Set<Role> adminRoles = new HashSet<>();
                adminRoles.add(adminRole);
                adminAccount.setRoles(adminRoles);
                accountRepository.save(adminAccount);

                Account userAccount = new Account();
                userAccount.setLogin_name("user");
                userAccount.setPassword(passwordEncoder.encode("user123"));
                Set<Role> userRoles = new HashSet<>();
                userRoles.add(userRole);
                userAccount.setRoles(userRoles);
                accountRepository.save(userAccount);

                System.out.println("Data loaded successfully!");
                System.out.println("Admin account: admin / admin123");
                System.out.println("User account: user / user123");
            }

            if (categoryRepository.count() == 0) {
                categoryRepository.save(createCategory("Đồng hồ"));
                categoryRepository.save(createCategory("Phụ kiện"));
                categoryRepository.save(createCategory("Điện thoại"));
                categoryRepository.save(createCategory("Laptop"));
                categoryRepository.save(createCategory("TV"));
            }

            if (productRepository.count() == 0) {
                Category watches = findCategoryByName(categoryRepository, "Đồng hồ");
                Category accessories = findCategoryByName(categoryRepository, "Phụ kiện");
                Category tv = findCategoryByName(categoryRepository, "TV");

                productRepository.save(createProduct("Omega Classic", 1490, svgDataUri("Omega Classic", "#1f2937"), watches));
                productRepository.save(createProduct("Casio Sport", 890, svgDataUri("Casio Sport", "#0f766e"), watches));
                productRepository.save(createProduct("Seiko Heritage", 1890, svgDataUri("Seiko Heritage", "#4b5563"), watches));
                productRepository.save(createProduct("Dây da Brown", 250, svgDataUri("Dây da Brown", "#92400e"), accessories));
                productRepository.save(createProduct("Smartwatch Mini", 2290, svgDataUri("Smartwatch Mini", "#1d4ed8"), watches));

                productRepository.save(createProduct("Samsung QLED 55", 18990, svgDataUri("Samsung QLED 55", "#111827"), tv));
                productRepository.save(createProduct("LG OLED C3", 24990, svgDataUri("LG OLED C3", "#7c3aed"), tv));
                productRepository.save(createProduct("Sony Bravia X85", 21990, svgDataUri("Sony Bravia X85", "#2563eb"), tv));
                productRepository.save(createProduct("TCL Mini LED 4K", 15990, svgDataUri("TCL Mini LED 4K", "#dc2626"), tv));
                productRepository.save(createProduct("Xiaomi TV A Pro", 12990, svgDataUri("Xiaomi TV A Pro", "#f97316"), tv));

                System.out.println("Sample products loaded successfully!");
                System.out.println("Added 5 extra TV products successfully!");
            }
        };
    }

    private Category createCategory(String name) {
        Category category = new Category();
        category.setName(name);
        return category;
    }

    private Category findCategoryByName(CategoryRepository categoryRepository, String name) {
        return categoryRepository.findAll().stream()
                .filter(category -> name.equals(category.getName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Category not found: " + name));
    }

    private String svgDataUri(String label, String backgroundColor) {
        String svg = """
                <svg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'>
                    <rect width='300' height='200' rx='18' fill='%s'/>
                    <circle cx='48' cy='48' r='20' fill='rgba(255,255,255,0.22)'/>
                    <text x='150' y='96' text-anchor='middle' font-size='22' font-family='Arial, sans-serif' fill='white'>%s</text>
                    <text x='150' y='126' text-anchor='middle' font-size='12' font-family='Arial, sans-serif' fill='white'>Product image</text>
                </svg>
                """.formatted(backgroundColor, label);

        return "data:image/svg+xml;charset=UTF-8," +
                URLEncoder.encode(svg, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private Product createProduct(String name, long price, String image, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setImage(image);
        product.setCategory(category);
        return product;
    }
}
