package com.smarte_shop.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarte_shop.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Bộ xử lý lỗi xác thực an ninh (AuthenticationEntryPoint) ở tầng bộ lọc Spring Security Filter Chain.
 * Kích hoạt khi khách hàng cố tình gọi API cần bảo mật nhưng không cung cấp JWT Token hoặc Token hết hạn (401 Unauthorized).
 *
 * @author Chuyên gia Spring Security
 * @since 1.0
 */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "Yêu cầu xác thực tài khoản không thành công. Vui lòng cung cấp mã token JWT hợp lệ.",
                request.getRequestURI()
        );

        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(errorResponse));
    }
}
