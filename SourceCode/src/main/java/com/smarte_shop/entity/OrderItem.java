package com.smarte_shop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Entity đại diện cho bảng 'order_items' trong cơ sở dữ liệu.
 * Lưu trữ chi tiết về từng sản phẩm, số lượng mua và giá bán cố định tại thời điểm thực hiện giao dịch.
 *
 * @author Senior Java Backend Developer
 * @since 1.0
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"order", "product"})
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Khóa chính tự tăng của bảng order_items.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Đơn hàng chứa chi tiết này.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @NotNull(message = "Đơn hàng liên kết không được để trống")
    private Order order;

    /**
     * Sản phẩm được đặt mua.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @NotNull(message = "Sản phẩm liên kết không được để trống")
    private Product product;

    /**
     * Số lượng sản phẩm được đặt mua.
     */
    @NotNull(message = "Số lượng mua không được để trống")
    @Min(value = 1, message = "Số lượng mua tối thiểu phải là 1")
    private Integer quantity;

    /**
     * Giá bán của sản phẩm tại thời điểm đặt đơn.
     */
    @NotNull(message = "Giá mua không được để trống")
    @DecimalMin(value = "0.0", message = "Giá mua không được âm")
    @Column(name = "price", precision = 19, scale = 2, nullable = false)
    private BigDecimal price;
}
