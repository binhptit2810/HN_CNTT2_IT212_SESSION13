package com.smarte_shop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity đại diện cho bảng 'roles' trong cơ sở dữ liệu.
 * Lưu trữ các vai trò phân quyền của hệ thống (ROLE_CUSTOMER, ROLE_STAFF, ROLE_MANAGER).
 *
 * @author Senior Java Backend Developer
 * @since 1.0
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "users")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Khóa chính tự tăng của bảng roles.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Tên vai trò (phải là duy nhất và không được trống).
     * Ví dụ: ROLE_CUSTOMER, ROLE_STAFF, ROLE_MANAGER.
     */
    @NotBlank(message = "Tên vai trò không được để trống")
    @Size(max = 50, message = "Tên vai trò không vượt quá 50 ký tự")
    @Column(name = "name", length = 50, unique = true, nullable = false)
    private String name;

    /**
     * Danh sách người dùng được gán vai trò này.
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();
}
