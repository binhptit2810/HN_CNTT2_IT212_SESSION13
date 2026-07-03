package com.smarte_shop.service.impl;

import com.smarte_shop.dto.OrderDTO;
import com.smarte_shop.dto.OrderItemDTO;
import com.smarte_shop.entity.Order;
import com.smarte_shop.entity.OrderItem;
import com.smarte_shop.entity.Product;
import com.smarte_shop.entity.User;
import com.smarte_shop.exception.BusinessException;
import com.smarte_shop.exception.ResourceNotFoundException;
import com.smarte_shop.repository.OrderRepository;
import com.smarte_shop.repository.ProductRepository;
import com.smarte_shop.repository.UserRepository;
import com.smarte_shop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lớp triển khai các nghiệp vụ phức tạp của {@link OrderService}.
 * Xử lý giao dịch nguyên tử (ACID) cho luồng trừ tồn kho và hoàn kho đơn hàng.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public OrderDTO.Response createOrder(OrderDTO.Create createDTO, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin tài khoản người đặt hàng với Username: " + username));

        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status("PENDING")
                .shippingAddress(createDTO.shippingAddress())
                .paymentMethod(createDTO.paymentMethod())
                .totalPrice(BigDecimal.ZERO)
                .orderItems(new ArrayList<>())
                .build();

        BigDecimal cumulativeTotalPrice = BigDecimal.ZERO;

        for (OrderItemDTO.Create itemDTO : createDTO.items()) {
            // Lấy sản phẩm sử dụng PESSIMISTIC_WRITE lock để tránh Race Condition (overselling)
            Product product = productRepository.findByIdForUpdate(itemDTO.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm có ID: " + itemDTO.productId()));

            if (!"ACTIVE".equalsIgnoreCase(product.getStatus())) {
                throw new BusinessException("Sản phẩm '" + product.getName() + "' hiện đã ngừng kinh doanh");
            }

            if (product.getStock() < itemDTO.quantity()) {
                throw new BusinessException("Sản phẩm '" + product.getName() + "' trong kho không đủ số lượng yêu cầu (Còn lại: " + product.getStock() + ")");
            }

            product.setStock(product.getStock() - itemDTO.quantity());
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemDTO.quantity())
                    .price(product.getPrice())
                    .build();

            order.addOrderItem(orderItem);

            BigDecimal itemCost = product.getPrice().multiply(BigDecimal.valueOf(itemDTO.quantity()));
            cumulativeTotalPrice = cumulativeTotalPrice.add(itemCost);
        }

        order.setTotalPrice(cumulativeTotalPrice);
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO.Response getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã ID: " + id));
        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO.Response> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
        return orders.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDTO.Response updateOrderStatus(Long id, OrderDTO.Update updateDTO) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã ID: " + id));

        String currentStatus = order.getStatus();
        String targetStatus = updateDTO.status().toUpperCase();

        if ("CANCELLED".equals(targetStatus) && !"CANCELLED".equals(currentStatus)) {
            for (OrderItem item : order.getOrderItems()) {
                Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm nguồn của OrderItem"));
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }

        order.setStatus(targetStatus);
        if (updateDTO.shippingAddress() != null && !updateDTO.shippingAddress().isBlank()) {
            order.setShippingAddress(updateDTO.shippingAddress());
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToResponse(updatedOrder);
    }

    private OrderDTO.Response mapToResponse(Order order) {
        List<OrderItemDTO.Response> itemResponses = order.getOrderItems().stream()
                .map(item -> new OrderItemDTO.Response(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice()
                )).collect(Collectors.toList());

        return new OrderDTO.Response(
                order.getId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getPaymentMethod(),
                order.getUser().getId(),
                order.getUser().getFullName(),
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
