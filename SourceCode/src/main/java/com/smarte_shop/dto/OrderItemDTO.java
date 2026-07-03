package com.smarte_shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Lớp bao gói chứa toàn bộ các DTO liên quan đến thực thể OrderItem.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public final class OrderItemDTO {

    // Ngăn chặn khởi tạo lớp bao gói
    private OrderItemDTO() {}

    /**
     * DTO đại diện cho một sản phẩm được thêm vào đơn hàng từ phía Client.
     */
    public record Create(
        @NotNull(message = "Mã sản phẩm không được để trống")
        Long productId,

        @NotNull(message = "Số lượng mua không được để trống")
        @Min(value = 1, message = "Số lượng mua tối thiểu phải là 1")
        Integer quantity
    ) {}

    /**
     * DTO trả thông tin chi tiết đơn hàng về phía Client.
     */
    public record Response(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal price
    ) {}
}
