package com.smarte_shop.security;

import com.smarte_shop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Lớp cấu hình an ninh toàn cục cho ứng dụng Smart E-Shop (Spring Security 6).
 * Định nghĩa cơ chế bộ lọc filter chain, quản lý xác thực định danh (Authentication) và phân quyền truy cập (RBAC).
 *
 * @author Chuyên gia Spring Security
 * @since 1.0
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final UserRepository userRepository;

    /**
     * Cấu hình SecurityFilterChain chính của Spring Security 6.
     * Sử dụng Lambda DSL và thiết lập an ninh Stateless kết hợp phân quyền RBAC.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Vô hiệu hóa CSRF (do sử dụng xác thực dạng Stateless token JWT)
            .csrf(AbstractHttpConfigurer::disable)
            
            // 2. Cấu hình CORS để cho phép các Client (Angular/React) gọi API
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 3. Phân quyền Endpoint theo cơ chế RBAC
            .authorizeHttpRequests(auth -> auth
                // Cho phép truy cập tự do trang tài liệu API Swagger/OpenAPI
                .requestMatchers(
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()
                
                // API Public: Cho phép tất cả truy cập tự do
                .requestMatchers("/api/v1/public/**").permitAll()
                .requestMatchers("/api/v1/users/register", "/api/v1/users/login").permitAll()
                
                // API Admin quản lý sản phẩm: Chỉ cho phép Nhân viên kho (STAFF) và Quản lý (MANAGER)
                .requestMatchers("/api/v1/admin/products/**").hasAnyRole("STAFF", "MANAGER")
                
                // API Admin quản lý người dùng: Chỉ cho phép Quản lý (MANAGER)
                .requestMatchers("/api/v1/admin/users/**").hasRole("MANAGER")
                
                // Mọi yêu cầu còn lại bắt buộc phải xác thực danh tính
                .anyRequest().authenticated()
            )
            
            // 4. Thiết lập Session vĩnh viễn không lưu trạng thái trên Server (Stateless)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // 5. Cấu hình AuthenticationProvider xác thực người dùng
            .authenticationProvider(authenticationProvider())
            
            // 6. Cấu hình bộ xử lý ngoại lệ an ninh (Custom Security Handlers)
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            
            // 7. Chèn Filter JWT xác thực Token trước bộ lọc UsernamePasswordAuthentication mặc định
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Định nghĩa cơ chế load thông tin người dùng từ cơ sở dữ liệu dựa trên Username.
     * Ánh xạ chính xác các Roles từ DB sang GrantedAuthorities của Spring Security.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .map(user -> org.springframework.security.core.userdetails.User.builder()
                        .username(user.getUsername())
                        .password(user.getPassword())
                        .authorities(user.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority(role.getName()))
                                .collect(Collectors.toList()))
                        .disabled(!"ACTIVE".equalsIgnoreCase(user.getStatus()))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));
    }

    /**
     * Cấu hình nhà cung cấp xác thực (AuthenticationProvider) mặc định của dự án.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Khởi tạo AuthenticationManager chịu trách nhiệm điều phối xác thực.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Định nghĩa thuật toán băm mật khẩu BCrypt độ mạnh cấp độ 10.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Cấu hình chính sách CORS mở rộng cho phép kết nối giữa Backend API và Frontend.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Collections.singletonList("*")); // Trong thực tế thay bằng domain của React/Angular
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Cache-Control", "Accept", "X-Requested-With"));
        configuration.setExposedHeaders(Collections.singletonList("Authorization"));
        configuration.setAllowCredentials(false);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
