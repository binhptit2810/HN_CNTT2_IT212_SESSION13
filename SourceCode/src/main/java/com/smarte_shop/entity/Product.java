package com.smarte_shop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity đại diện cho bảng 'products' trong cơ sở dữ liệu.
 * Lưu trữ thông tin chi tiết của sản phẩm (Điện thoại, Laptop), giá bán và tình trạng tồn kho.
 *
 * @author Senior Java Backend Developer
 * @since 1.0
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "orderItems")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Khóa chính tự tăng của bảng products.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Tên sản phẩm.
     */
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 255, message = "Tên sản phẩm không vượt quá 255 ký tự")
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Mô tả chi tiết và thông số kỹ thuật của sản phẩm.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Giá bán sản phẩm.
     */
    @NotNull(message = "Giá sản phẩm không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá sản phẩm phải lớn hơn 0")
    @Digits(integer = 12, fraction = 2, message = "Giá sản phẩm không đúng định dạng số tiền")
    @Column(name = "price", precision = 19, scale = 2, nullable = false)
    private BigDecimal price;

    /**
     * Số lượng tồn kho hiện có của sản phẩm.
     */
    @NotNull(message = "Số lượng tồn kho không được để trống")
    @Min(value = 0, message = "Số lượng tồn kho không được âm")
    @Column(name = "stock", nullable = false)
    private Integer stock;

    /**
     * Danh mục sản phẩm (ví dụ: Điện thoại, Laptop).
     */
    @NotBlank(message = "Danh mục sản phẩm không được để trống")
    @Size(max = 50, message = "Danh mục không vượt quá 50 ký tự")
    @Column(name = "category", length = 50, nullable = false)
    private String category;

    /**
     * Trạng thái kinh doanh sản phẩm.
     * Giá trị: ACTIVE, INACTIVE.
     */
    @Builder.Default
    @Column(name = "status", length = 20, nullable = false)
    private String status = "ACTIVE";

    /**
     * Thời gian sản phẩm được tạo mới trên hệ thống.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời gian cập nhật thông tin sản phẩm gần nhất.
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Danh sách các chi tiết đơn hàng (OrderItems) chứa sản phẩm này.
     */
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();
}
