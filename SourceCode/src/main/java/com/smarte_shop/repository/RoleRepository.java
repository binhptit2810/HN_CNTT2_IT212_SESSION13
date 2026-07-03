package com.smarte_shop.repository;

import com.smarte_shop.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository cung cấp các thao tác truy vấn dữ liệu từ cơ sở dữ liệu cho thực thể {@link Role}.
 * Kế thừa {@link JpaRepository} để sử dụng các phương thức CRUD chuẩn của Spring Data JPA.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Tìm kiếm vai trò phân quyền theo tên duy nhất.
     *
     * @param name Tên vai trò cần tìm (ví dụ: ROLE_CUSTOMER, ROLE_STAFF, ROLE_MANAGER).
     * @return Optional chứa thông tin Role nếu tồn tại.
     */
    Optional<Role> findByName(String name);
}
