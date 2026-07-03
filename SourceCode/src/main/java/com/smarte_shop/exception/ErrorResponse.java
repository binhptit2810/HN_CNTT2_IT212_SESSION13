package com.smarte_shop.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Lớp DTO dạng Record định nghĩa cấu trúc dữ liệu JSON chuẩn phản hồi về phía Client khi hệ thống xảy ra lỗi.
 * Sử dụng {@link JsonInclude} để bỏ qua trường 'errors' nếu không phải lỗi Validation.
 *
 * @param timestamp Thời điểm xảy ra lỗi.
 * @param status    Mã trạng thái HTTP (HTTP Status Code).
 * @param error     Tên lỗi tiêu chuẩn (ví dụ: Bad Request, Not Found, Forbidden).
 * @param message   Thông báo mô tả lỗi chi tiết cho client.
 * @param path      Đường dẫn URI xảy ra lỗi.
 * @param errors    Bản đồ chi tiết các trường bị lỗi (chỉ xuất hiện đối với lỗi Validation).
 * 
 * @author Senior Backend Developer
 * @since 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
    String timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> errors
) {
    /**
     * Constructor phụ hỗ trợ khởi tạo nhanh không có thông tin chi tiết lỗi validation.
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this(LocalDateTime.now().toString(), status, error, message, path, null);
    }
}
