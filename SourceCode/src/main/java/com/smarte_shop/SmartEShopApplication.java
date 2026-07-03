package com.smarte_shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy (Main Application Entry Point) của dự án Smart E-Shop.
 * Kích hoạt cơ chế cấu hình tự động và quét các Component của Spring Boot.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@SpringBootApplication
public class SmartEShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartEShopApplication.class, args);
    }
}
