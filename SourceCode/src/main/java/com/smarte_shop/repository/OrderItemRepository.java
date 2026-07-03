package com.smarte_shop.repository;

import com.smarte_shop.entity.OrderItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository cung cấp các thao tác truy vấn dữ liệu từ cơ sở dữ liệu cho thực thể {@link OrderItem}.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Tìm danh sách các mặt hàng chi tiết thuộc về một mã đơn đặt hàng.
     * Sử dụng EntityGraph để nạp trước (Eager Fetch) thông tin sản phẩm nguồn của từng item, tránh lỗi N+1 query.
     *
     * @param orderId Mã đơn đặt hàng.
     * @return Danh sách chi tiết các sản phẩm trong đơn hàng.
     */
    @EntityGraph(attributePaths = {"product"})
    List<OrderItem> findByOrderId(Long orderId);
}
