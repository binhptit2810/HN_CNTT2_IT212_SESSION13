package com.smarte_shop.service;

import com.smarte_shop.dto.OrderDTO;
import java.util.List;

/**
 * Interface cung cấp các dịch vụ nghiệp vụ liên quan đến Đơn hàng, thanh toán và xử lý đơn.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public interface OrderService {

    /**
     * Khởi tạo đơn đặt hàng mới.
     * Thực hiện các bước kiểm tra tồn kho nghiêm ngặt bằng khóa bi quan, trừ tồn kho khả dụng,
     * chốt giá sản phẩm thời gian thực và lưu đơn hàng.
     *
     * @param createDTO Thông tin đơn đặt hàng từ Client.
     * @param username  Tên đăng nhập (Username) của khách hàng đặt đơn.
     * @return OrderDTO.Response Thông tin chi tiết đơn hàng sau khi tạo thành công.
     */
    OrderDTO.Response createOrder(OrderDTO.Create createDTO, String username);

    /**
     * Tra cứu chi tiết đơn hàng theo ID.
     * Tận dụng tối ưu hóa truy vấn để tránh N+1 Query.
     *
     * @param id Mã đơn hàng.
     * @return OrderDTO.Response Chi tiết đơn hàng.
     */
    OrderDTO.Response getOrderById(Long id);

    /**
     * Lấy toàn bộ danh sách lịch sử đơn hàng của một người dùng.
     *
     * @param userId ID khách hàng.
     * @return List đơn hàng của người dùng.
     */
    List<OrderDTO.Response> getUserOrders(Long userId);

    /**
     * Cập nhật trạng thái đơn hàng (Dành cho Nhân viên kho / Quản lý xử lý đơn).
     * Hỗ trợ tự động hoàn lại tồn kho nếu đơn hàng bị hủy bỏ (CANCELLED).
     *
     * @param id        Mã đơn hàng cần cập nhật.
     * @param updateDTO DTO chứa trạng thái mới.
     * @return OrderDTO.Response Thông tin đơn hàng sau khi cập nhật.
     */
    OrderDTO.Response updateOrderStatus(Long id, OrderDTO.Update updateDTO);
}
