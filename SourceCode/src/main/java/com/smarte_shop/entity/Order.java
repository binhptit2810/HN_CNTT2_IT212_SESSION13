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
 * Entity đại diện cho bảng 'orders' trong cơ sở dữ liệu.
 * Lưu trữ thông tin tổng quan về đơn đặt hàng, trạng thái xử lý và thanh toán.
 *
 * @author Senior Java Backend Developer
 * @since 1.0
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "orderItems")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Khóa chính tự tăng của bảng orders.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Tài khoản người dùng (Khách hàng) thực hiện đặt đơn.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "Thông tin khách hàng không được để trống")
    private User user;

    /**
     * Thời điểm khách hàng nhấn đặt đơn.
     */
    @NotNull(message = "Ngày đặt hàng không được để trống")
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    /**
     * Trạng thái hiện tại của đơn hàng.
     * Giá trị: PENDING, PAID, SHIPPING, COMPLETED, CANCELLED.
     */
    @NotBlank(message = "Trạng thái đơn hàng không được để trống")
    @Column(name = "status", length = 50, nullable = false)
    private String status;

    /**
     * Tổng số tiền cần thanh toán của đơn hàng.
     */
    @NotNull(message = "Tổng tiền đơn hàng không được để trống")
    @DecimalMin(value = "0.0", message = "Tổng tiền không được âm")
    @Column(name = "total_price", precision = 19, scale = 2, nullable = false)
    private BigDecimal totalPrice;

    /**
     * Địa chỉ nhận hàng chi tiết.
     */
    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 255, message = "Địa chỉ không vượt quá 255 ký tự")
    @Column(name = "shipping_address", nullable = false)
    private String shippingAddress;

    /**
     * Phương thức thanh toán khách hàng lựa chọn (COD, MOMO, VNPAY).
     */
    @NotBlank(message = "Phương thức thanh toán không được để trống")
    @Column(name = "payment_method", length = 50, nullable = false)
    private String paymentMethod;

    /**
     * Thời gian đơn hàng được khởi tạo trong hệ thống.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời gian cập nhật trạng thái đơn hàng gần nhất.
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Chi tiết các mặt hàng nằm trong đơn hàng này.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    /**
     * Helper method để thêm OrderItem vào đơn hàng và thiết lập quan hệ hai chiều.
     */
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    /**
     * Helper method để loại bỏ OrderItem khỏi đơn hàng và giải phóng liên kết.
     */
    public void removeOrderItem(OrderItem item) {
        orderItems.remove(item);
        item.setOrder(null);
    }
}
