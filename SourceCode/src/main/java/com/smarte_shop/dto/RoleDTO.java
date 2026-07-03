package com.smarte_shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Lớp bao gói (Enclosing Class) chứa toàn bộ các DTO liên quan đến thực thể Role.
 * Sử dụng Java 21 Record để đảm bảo tính bất biến (Immutability) và cấu trúc code tinh gọn.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public final class RoleDTO {

    // Ngăn chặn khởi tạo lớp bao gói
    private RoleDTO() {}

    /**
     * DTO dùng để tiếp nhận yêu cầu tạo mới vai trò từ Client.
     *
     * @param name Tên vai trò (không trống, tối đa 50 ký tự).
     */
    public record Create(
        @NotBlank(message = "Tên vai trò không được để trống")
        @Size(max = 50, message = "Tên vai trò không vượt quá 50 ký tự")
        String name
    ) {}

    /**
     * DTO dùng để tiếp nhận yêu cầu cập nhật thông tin vai trò từ Client.
     *
     * @param name Tên vai trò mới cần cập nhật.
     */
    public record Update(
        @NotBlank(message = "Tên vai trò không được để trống")
        @Size(max = 50, message = "Tên vai trò không vượt quá 50 ký tự")
        String name
    ) {}

    /**
     * DTO dùng để trả thông tin vai trò về phía Client.
     *
     * @param id   Mã định danh duy nhất của vai trò.
     * @param name Tên vai trò.
     */
    public record Response(
        Long id,
        String name
    ) {}
}
