package com.smarte_shop.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Lớp bao gói chứa toàn bộ các DTO liên quan đến thực thể User.
 * Đảm bảo phân tách hoàn toàn dữ liệu đầu vào và đầu ra của tài khoản, bảo mật mật khẩu.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public final class UserDTO {

    // Ngăn chặn khởi tạo lớp bao gói
    private UserDTO() {}

    /**
     * DTO tiếp nhận dữ liệu đăng ký/tạo mới tài khoản người dùng.
     */
    public record Create(
        @NotBlank(message = "Tên tài khoản không được để trống")
        @Size(min = 4, max = 50, message = "Tên tài khoản phải từ 4 đến 50 ký tự")
        String username,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 6, message = "Mật khẩu phải chứa ít nhất 6 ký tự")
        String password,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên không vượt quá 100 ký tự")
        String fullName,

        @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?[0-9]{9,10}$", message = "Số điện thoại không đúng định dạng Việt Nam")
        String phone,

        @NotEmpty(message = "Phải gán ít nhất một vai trò cho người dùng")
        Set<Long> roleIds
    ) {}

    /**
     * DTO tiếp nhận dữ liệu cập nhật thông tin tài khoản.
     */
    public record Update(
        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
        String email,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên không vượt quá 100 ký tự")
        String fullName,

        @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?[0-9]{9,10}$", message = "Số điện thoại không đúng định dạng Việt Nam")
        String phone,

        @NotBlank(message = "Trạng thái không được để trống")
        String status,

        @NotEmpty(message = "Phải gán ít nhất một vai trò cho người dùng")
        Set<Long> roleIds
    ) {}

    /**
     * DTO trả về thông tin tài khoản cho phía Client.
     */
    public record Response(
        Long id,
        String username,
        String email,
        String fullName,
        String phone,
        String status,
        Set<RoleDTO.Response> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {}
}
