package com.smarte_shop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Lớp bao gói chứa toàn bộ các DTO liên quan đến thực thể Order.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public final class OrderDTO {

    // Ngăn chặn khởi tạo lớp bao gói
    private OrderDTO() {}

    /**
     * DTO tiếp nhận yêu cầu đặt hàng mới.
     */
    public record Create(
        @NotBlank(message = "Địa chỉ giao hàng không được để trống")
        @Size(max = 255, message = "Địa chỉ giao hàng không vượt quá 255 ký tự")
        String shippingAddress,

        @NotBlank(message = "Phương thức thanh toán không được để trống")
        String paymentMethod,

        @NotEmpty(message = "Đơn hàng phải chứa ít nhất một sản phẩm")
        @Valid
        List<OrderItemDTO.Create> items
    ) {}

    /**
     * DTO tiếp nhận yêu cầu cập nhật trạng thái đơn hàng (Dành cho Admin/Quản lý).
     */
    public record Update(
        @NotBlank(message = "Trạng thái đơn hàng không được để trống")
        String status,

        @Size(max = 255, message = "Địa chỉ không vượt quá 255 ký tự")
        String shippingAddress
    ) {}

    /**
     * DTO trả thông tin chi tiết đơn hàng cho Client.
     */
    public record Response(
        Long id,
        LocalDateTime orderDate,
        String status,
        BigDecimal totalPrice,
        String shippingAddress,
        String paymentMethod,
        Long userId,
        String userFullName,
        List<OrderItemDTO.Response> orderItems,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {}
}
