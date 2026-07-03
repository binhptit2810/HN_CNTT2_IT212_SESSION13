package com.smarte_shop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entity đại diện cho bảng 'users' trong cơ sở dữ liệu.
 * Lưu trữ thông tin tài khoản và định danh của khách hàng và nhân viên hệ thống.
 *
 * @author Senior Java Backend Developer
 * @since 1.0
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"roles", "orders"})
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Khóa chính tự tăng của bảng users.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Tên tài khoản đăng nhập (Username).
     */
    @NotBlank(message = "Tên tài khoản không được để trống")
    @Size(min = 4, max = 50, message = "Tên tài khoản phải từ 4 đến 50 ký tự")
    @Column(name = "username", length = 50, unique = true, nullable = false)
    private String username;

    /**
     * Email duy nhất trên hệ thống.
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
    @Column(name = "email", length = 100, unique = true, nullable = false)
    private String email;

    /**
     * Mật khẩu đã được băm (hash) bảo mật.
     */
    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 6, max = 255, message = "Mật khẩu băm phải hợp lệ")
    @Column(name = "password", length = 255, nullable = false)
    private String password;

    /**
     * Họ tên đầy đủ của người dùng.
     */
    @NotBlank(message = "Họ tên không được để trống")
    @Size(max = 100, message = "Họ tên không được vượt quá 100 ký tự")
    @Column(name = "full_name", length = 100, nullable = false)
    private String fullName;

    /**
     * Số điện thoại liên lạc.
     */
    @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?[0-9]{9,10}$", message = "Số điện thoại không đúng định dạng Việt Nam")
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * Trạng thái hoạt động của tài khoản.
     * Giá trị: ACTIVE, INACTIVE, LOCKED.
     */
    @Builder.Default
    @Column(name = "status", length = 20, nullable = false)
    private String status = "ACTIVE";

    /**
     * Thời gian tạo bản ghi tài khoản.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời gian cập nhật bản ghi tài khoản gần nhất.
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Danh sách các vai trò (Roles) được gán cho người dùng này.
     */
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * Lịch sử các đơn hàng đã đặt bởi người dùng này.
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
}
