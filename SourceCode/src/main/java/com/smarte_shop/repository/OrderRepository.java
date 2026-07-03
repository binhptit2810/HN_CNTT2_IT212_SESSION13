package com.smarte_shop.repository;

import com.smarte_shop.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository cung cấp các thao tác truy vấn dữ liệu từ cơ sở dữ liệu cho thực thể {@link Order}.
 * Tận dụng `@EntityGraph` để tối ưu hóa hiệu năng, loại bỏ hoàn toàn lỗi N+1 Query cho luồng xử lý đơn hàng phức tạp.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Tìm kiếm chi tiết đơn đặt hàng theo ID duy nhất.
     * Nạp trước thông tin tài khoản người đặt (user) và toàn bộ danh sách sản phẩm đã mua (orderItems) 
     * cùng thông tin sản phẩm nguồn của từng item trong 1 query duy nhất qua cơ chế JOIN FETCH.
     *
     * @param id Mã đơn hàng cần tra cứu.
     * @return Optional chứa thông tin Order đầy đủ liên kết.
     */
    @Override
    @EntityGraph(attributePaths = {"user", "orderItems", "orderItems.product"})
    Optional<Order> findById(Long id);

    /**
     * Lấy toàn bộ danh sách lịch sử đơn hàng của một người dùng (Khách hàng).
     * Sắp xếp theo ngày đặt đơn mới nhất lên đầu.
     * Nạp trước danh sách các chi tiết mua hàng và tên sản phẩm để tránh N+1 khi hiển thị ở giao diện của Khách hàng.
     *
     * @param userId ID tài khoản khách hàng.
     * @return Danh sách đơn hàng kèm chi tiết sản phẩm.
     */
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product"})
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    /**
     * Tìm kiếm danh sách các đơn hàng theo trạng thái đơn hàng (PENDING, PAID, SHIPPING, COMPLETED, CANCELLED).
     * Dùng cho Nhân viên kho hoặc Quản lý lọc đơn hàng để xử lý đóng gói/vận chuyển (UC11).
     *
     * @param status Trạng thái đơn hàng.
     * @return Danh sách các đơn hàng ở trạng thái yêu cầu.
     */
    List<Order> findByStatus(String status);
}
