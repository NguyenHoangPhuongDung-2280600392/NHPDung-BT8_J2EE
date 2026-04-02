package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import jakarta.validation.constraints.*;

@Data
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Column(nullable = false, length = 255)
    private String name;

    @NotNull(message = "Giá sản phẩm không được để trống")
    @Min(value = 1)
    @Max(value = 9999999)
    @Column(nullable = false)
    private long price;

    @Size(max = 1000, message = "Link ảnh không được vượt quá 1000 ký tự")
    @Column(length = 1000)
    private String image;

    @NotNull(message = "Vui lòng chọn danh mục")
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

}