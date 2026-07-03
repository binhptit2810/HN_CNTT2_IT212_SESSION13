package com.smarte_shop.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Lớp bao gói chứa toàn bộ các DTO liên quan đến thực thể Product.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public final class ProductDTO {

    // Ngăn chặn khởi tạo lớp bao gói
    private ProductDTO() {}

    /**
     * DTO tiếp nhận thông tin khi thêm mới sản phẩm vào hệ thống.
     */
    public record Create(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 255, message = "Tên sản phẩm không vượt quá 255 ký tự")
        String name,

        String description,

        @NotNull(message = "Giá bán không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá bán sản phẩm phải lớn hơn 0")
        @Digits(integer = 12, fraction = 2, message = "Giá bán không đúng định dạng tiền tệ")
        BigDecimal price,

        @NotNull(message = "Số lượng tồn kho không được để trống")
        @Min(value = 0, message = "Số lượng tồn kho không được là số âm")
        Integer stock,

        @NotBlank(message = "Danh mục sản phẩm không được để trống")
        @Size(max = 50, message = "Danh mục sản phẩm không vượt quá 50 ký tự")
        String category
    ) {}

    /**
     * DTO tiếp nhận thông tin cập nhật sản phẩm.
     */
    public record Update(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 255, message = "Tên sản phẩm không vượt quá 255 ký tự")
        String name,

        String description,

        @NotNull(message = "Giá bán không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá bán sản phẩm phải lớn hơn 0")
        @Digits(integer = 12, fraction = 2, message = "Giá bán không đúng định dạng tiền tệ")
        BigDecimal price,

        @NotNull(message = "Số lượng tồn kho không được để trống")
        @Min(value = 0, message = "Số lượng tồn kho không được là số âm")
        Integer stock,

        @NotBlank(message = "Danh mục sản phẩm không được để trống")
        @Size(max = 50, message = "Danh mục sản phẩm không vượt quá 50 ký tự")
        String category,

        @NotBlank(message = "Trạng thái không được để trống")
        String status
    ) {}

    /**
     * DTO chứa thông tin sản phẩm gửi trả về cho Client.
     */
    public record Response(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String category,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {}
}
