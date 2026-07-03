package com.smarte_shop.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Dịch vụ xử lý mã thông báo JSON Web Token (JWT).
 * Đảm nhận nhiệm vụ sinh mới, trích xuất dữ liệu Claims, giải mã chữ ký số và kiểm tra tính hợp lệ của token JWT.
 *
 * @author Chuyên gia Spring Security
 * @since 1.0
 */
@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Trích xuất tên người dùng (Subject) được lưu trong JWT Token.
     *
     * @param token Chuỗi mã thông báo JWT.
     * @return Username đăng nhập.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Trích xuất một giá trị thuộc tính Claims cụ thể từ token thông qua ClaimsResolver function.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Sinh mới Access Token chỉ chứa thông tin cơ bản của User.
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Sinh mới Access Token chứa thêm các claims mở rộng (ví dụ: danh sách vai trò phân quyền).
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    /**
     * Xây dựng cấu trúc JWT Token và thực hiện ký số điện tử HMAC-SHA256.
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Kiểm tra tính hợp lệ của JWT Token đối chiếu với thông tin User Details của hệ thống.
     * Xác nhận token chưa bị hết hạn và trùng khớp tên tài khoản.
     *
     * @param token       Chuỗi mã thông báo JWT.
     * @param userDetails Thông tin tài khoản nạp từ CSDL.
     * @return true nếu hợp lệ, ngược lại false.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Kiểm tra xem thời hạn sử dụng của Token đã kết thúc chưa.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Trích xuất thời điểm hết hạn của Token.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Giải mã toàn bộ Claims của Token sử dụng khóa bảo mật Secret Key.
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Chuyển đổi khóa bí mật dạng chuỗi Hex sang định dạng Key mật mã an toàn của Java.
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
