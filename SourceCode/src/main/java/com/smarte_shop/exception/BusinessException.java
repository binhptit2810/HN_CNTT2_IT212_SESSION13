package com.smarte_shop.exception;

/**
 * Ngoại lệ tùy biến ném ra khi có lỗi vi phạm các quy tắc nghiệp vụ của hệ thống 
 * (ví dụ: sản phẩm hết hàng khi đặt đơn, tài khoản bị khóa, trùng lặp thông tin đăng ký).
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Khởi tạo ngoại lệ kèm theo thông điệp chi tiết.
     *
     * @param message Thông điệp mô tả lỗi.
     */
    public BusinessException(String message) {
        super(message);
    }
}
