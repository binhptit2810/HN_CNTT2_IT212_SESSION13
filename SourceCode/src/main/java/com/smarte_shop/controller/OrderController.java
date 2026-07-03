package com.smarte_shop.controller;

import com.smarte_shop.dto.OrderDTO;
import com.smarte_shop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * REST Controller cung cấp các API liên quan đến quy trình Đặt hàng, Thanh toán và Quản lý đơn hàng.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Order Management", description = "Các API đặt hàng, lịch sử mua hàng, và xử lý duyệt/giao/hủy đơn hàng")
public class OrderController {

    private final OrderService orderService;

    /**
     * API Khởi tạo đơn đặt hàng mới cho người dùng hiện hành.
     * Trích xuất thông tin an toàn từ Principal của Spring Security để ngăn chặn lỗi bảo mật IDOR.
     *
     * @param principal Đối tượng an ninh chứa thông tin tài khoản đang đăng nhập.
     * @param createDTO Thông tin giỏ hàng và thanh toán.
     * @return ResponseEntity chứa OrderDTO.Response và mã trạng thái 201 Created.
     */
    @PostMapping
    @Operation(summary = "Tạo đơn đặt hàng mới", description = "Khởi tạo đơn đặt hàng, tự động kiểm tra và trừ tồn kho sử dụng khóa bi quan, chốt giá bán sản phẩm")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Đặt hàng thành công",
            content = @Content(schema = @Schema(implementation = OrderDTO.Response.class))),
        @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ hoặc sản phẩm hết hàng", content = @Content)
    })
    public ResponseEntity<OrderDTO.Response> createOrder(
            @Parameter(hidden = true) Principal principal,
            @Valid @RequestBody OrderDTO.Create createDTO) {
        OrderDTO.Response response = orderService.createOrder(createDTO, principal.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * API Tra cứu thông tin chi tiết một đơn đặt hàng theo ID.
     *
     * @param id ID đơn hàng.
     * @return ResponseEntity chứa OrderDTO.Response.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết đơn hàng theo ID", description = "Xem chi tiết đơn hàng, danh sách sản phẩm đã mua và trạng thái xử lý")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tìm thấy đơn hàng",
            content = @Content(schema = @Schema(implementation = OrderDTO.Response.class))),
        @ApiResponse(responseCode = "404", description = "Đơn hàng không tồn tại", content = @Content)
    })
    public ResponseEntity<OrderDTO.Response> getOrderById(
            @Parameter(description = "Mã đơn hàng cần tìm", required = true)
            @PathVariable Long id) {
        OrderDTO.Response response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * API Lấy toàn bộ danh sách đơn đặt hàng của một Khách hàng cụ thể.
     *
     * @param userId ID khách hàng cần lọc lịch sử đặt hàng.
     * @return ResponseEntity chứa danh sách DTO lịch sử mua hàng.
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Lấy lịch sử đơn hàng của User", description = "Xem lại toàn bộ lịch sử các đơn hàng đã đặt bởi một người dùng cụ thể")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Trả về lịch sử đơn hàng thành công", content = @Content)
    })
    public ResponseEntity<List<OrderDTO.Response>> getUserOrders(
            @Parameter(description = "ID người dùng cần lấy lịch sử", required = true)
            @PathVariable Long userId) {
        List<OrderDTO.Response> response = orderService.getUserOrders(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * API Cập nhật trạng thái đơn hàng (Duyệt/Giao hàng/Hủy đơn) - Dành cho Admin/Nhân sự kho/Quản lý.
     *
     * @param id        Mã đơn hàng cần cập nhật.
     * @param updateDTO DTO trạng thái mới cần thiết lập.
     * @return ResponseEntity chứa dữ liệu đơn hàng đã cập nhật.
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Cập nhật trạng thái đơn hàng", description = "Cho phép cập nhật trạng thái đơn hàng (COMPLETED, CANCELLED) và địa chỉ nhận hàng. Tự động hoàn kho nếu chuyển trạng thái sang CANCELLED.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cập nhật đơn hàng thành công",
            content = @Content(schema = @Schema(implementation = OrderDTO.Response.class))),
        @ApiResponse(responseCode = "400", description = "Trạng thái hoặc dữ liệu cập nhật không hợp lệ", content = @Content),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng cần sửa", content = @Content)
    })
    public ResponseEntity<OrderDTO.Response> updateOrderStatus(
            @Parameter(description = "Mã đơn hàng cần cập nhật trạng thái", required = true)
            @PathVariable Long id,
            @Valid @RequestBody OrderDTO.Update updateDTO) {
        OrderDTO.Response response = orderService.updateOrderStatus(id, updateDTO);
        return ResponseEntity.ok(response);
    }
}
