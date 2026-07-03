package com.smarte_shop.repository;

import com.smarte_shop.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository cung cấp các thao tác truy vấn dữ liệu từ cơ sở dữ liệu cho thực thể {@link User}.
 * Cấu hình sử dụng {@link EntityGraph} để giải quyết triệt để lỗi N+1 Query đối với quan hệ Nhiều-Nhiều với {@link com.smarte_shop.entity.Role}.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm kiếm tài khoản người dùng theo Username đăng nhập.
     * Sử dụng EntityGraph để nạp trước (Eager Fetch) danh sách Roles trong cùng 1 câu SQL.
     * Thường dùng trong luồng Spring Security LoadUserByUsername.
     *
     * @param username Tên đăng nhập.
     * @return Optional chứa thông tin User đầy đủ Roles.
     */
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByUsername(String username);

    /**
     * Tìm kiếm tài khoản người dùng theo Email.
     * Sử dụng EntityGraph để nạp trước danh sách Roles trong cùng 1 câu SQL.
     *
     * @param email Địa chỉ email đăng ký.
     * @return Optional chứa thông tin User đầy đủ Roles.
     */
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByEmail(String email);

    /**
     * Kiểm tra sự tồn tại của Username trên hệ thống (dùng trong luồng Đăng ký tài khoản).
     *
     * @param username Tên đăng nhập cần kiểm tra.
     * @return true nếu đã tồn tại, ngược lại false.
     */
    boolean existsByUsername(String username);

    /**
     * Kiểm tra sự tồn tại của Email trên hệ thống (dùng trong luồng Đăng ký tài khoản).
     *
     * @param email Email cần kiểm tra.
     * @return true nếu đã tồn tại, ngược lại false.
     */
    boolean existsByEmail(String email);
}
