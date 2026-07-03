package com.smarte_shop.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Bộ lọc xác thực JWT (JwtAuthenticationFilter).
 * Đánh chặn tất cả các HTTP request đầu vào của hệ thống, trích xuất Header Authorization,
 * giải mã mã thông báo Bearer JWT để xác thực định danh và thiết lập an ninh vào {@link SecurityContextHolder}.
 *
 * @author Chuyên gia Spring Security
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        // 1. Trích xuất thuộc tính header 'Authorization'
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // Kiểm tra định dạng hợp lệ của chuỗi Authorization Header (bắt buộc phải có tiền tố Bearer )
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Cắt bỏ tiền tố 'Bearer ' để lấy JWT Token thô
        jwt = authHeader.substring(7);
        username = jwtService.extractUsername(jwt);

        // 2. Thực hiện xác thực nếu lấy được Username và User chưa được xác thực trong SecurityContext
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            
            // Kiểm tra chữ ký và tính hợp lệ của token
            if (jwtService.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                
                // Cập nhật cấu hình đăng nhập vào Security Context để các bộ lọc sau nhận biết tài khoản hợp lệ
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // Chuyển tiếp request sang Filter tiếp theo trong Filter Chain
        filterChain.doFilter(request, response);
    }
}
