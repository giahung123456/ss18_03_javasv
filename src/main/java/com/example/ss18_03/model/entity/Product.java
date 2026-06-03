package com.example.ss18_03.model.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm trà sữa không được để trống")
    @Column(nullable = false)
    private String name;

    private String description;

    @NotNull(message = "Giá sản phẩm không được để trống")
    @Positive(message = "Giá sản phẩm phải lớn hơn 0")
    @Column(nullable = false)
    private BigDecimal price; // Dùng BigDecimal để đảm bảo tính toán tiền tệ chính xác, không dùng double/float

    @NotBlank(message = "Kích thước (Size) không được để trống")
    private String size; // Ví dụ: M, L, XL

    private String toppings; // Ví dụ: Trân châu hoàng kim, thạch củ năng, kem cheese
}
