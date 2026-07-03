package com.smarte_shop.exception;

/**
 * Ngoại lệ tùy biến ném ra khi không tìm thấy tài nguyên được yêu cầu trong cơ sở dữ liệu (User, Product, Order).
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public class ResourceNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;

    /**
     * Khởi tạo ngoại lệ kèm theo thông điệp chi tiết.
     *
     * @param message Thông điệp mô tả lỗi.
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
