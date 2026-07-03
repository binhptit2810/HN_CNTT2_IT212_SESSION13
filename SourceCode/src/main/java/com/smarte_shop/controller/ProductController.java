package com.smarte_shop.controller;

import com.smarte_shop.dto.ProductDTO;
import com.smarte_shop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller cung cấp các API liên quan đến quản lý danh mục và thông tin Sản phẩm.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product Management", description = "Các API duyệt xem danh mục sản phẩm, tìm kiếm sản phẩm và quản lý kho hàng")
public class ProductController {

    private final ProductService productService;

    /**
     * API thêm mới sản phẩm vào kho hàng (Chỉ dành cho ADMIN / STAFF / MANAGER).
     */
    @PostMapping
    @Operation(summary = "Tạo sản phẩm mới", description = "Thêm một sản phẩm (Điện thoại/Laptop) mới vào danh mục bán của hệ thống")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Tạo sản phẩm thành công",
            content = @Content(schema = @Schema(implementation = ProductDTO.Response.class))),
        @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ", content = @Content)
    })
    public ResponseEntity<ProductDTO.Response> createProduct(@Valid @RequestBody ProductDTO.Create createDTO) {
        ProductDTO.Response response = productService.createProduct(createDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * API cập nhật thông tin sản phẩm có sẵn.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật sản phẩm", description = "Cập nhật tên, mô tả, giá bán, tồn kho, danh mục và trạng thái sản phẩm")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công",
            content = @Content(schema = @Schema(implementation = ProductDTO.Response.class))),
        @ApiResponse(responseCode = "400", description = "Dữ liệu cập nhật không hợp lệ", content = @Content),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy sản phẩm cần cập nhật", content = @Content)
    })
    public ResponseEntity<ProductDTO.Response> updateProduct(
            @Parameter(description = "ID sản phẩm cần cập nhật", required = true)
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO.Update updateDTO) {
        ProductDTO.Response response = productService.updateProduct(id, updateDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * API xem chi tiết một sản phẩm theo ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Xem sản phẩm theo ID", description = "Xem chi tiết một sản phẩm theo mã định danh")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tìm thấy sản phẩm",
            content = @Content(schema = @Schema(implementation = ProductDTO.Response.class))),
        @ApiResponse(responseCode = "404", description = "Sản phẩm không tồn tại", content = @Content)
    })
    public ResponseEntity<ProductDTO.Response> getProductById(
            @Parameter(description = "ID sản phẩm cần xem chi tiết", required = true)
            @PathVariable Long id) {
        ProductDTO.Response response = productService.getProductById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * API duyệt danh sách sản phẩm phân trang theo Danh mục (Điện thoại / Laptop).
     */
    @GetMapping("/category")
    @Operation(summary = "Lấy sản phẩm theo danh mục", description = "Duyệt danh sách sản phẩm đang mở bán phân trang theo danh mục (category)")
    public ResponseEntity<Page<ProductDTO.Response>> getProductsByCategory(
            @Parameter(description = "Tên danh mục (ví dụ: Điện thoại, Laptop)", required = true)
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        
        Pageable pageable = createPageable(page, size, sort);
        Page<ProductDTO.Response> response = productService.getProductsByCategory(category, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * API tìm kiếm sản phẩm nâng cao.
     */
    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm sản phẩm", description = "Tìm kiếm sản phẩm phân trang theo từ khóa tên sản phẩm (không phân biệt hoa thường)")
    public ResponseEntity<Page<ProductDTO.Response>> searchProducts(
            @Parameter(description = "Từ khóa tìm kiếm trong tên sản phẩm", required = true)
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {

        Pageable pageable = createPageable(page, size, sort);
        Page<ProductDTO.Response> response = productService.searchProducts(query, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Helper method hỗ trợ chuyển đổi tham số sort string từ Client sang Pageable của Spring Data.
     */
    private Pageable createPageable(int page, int size, String sort) {
        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        Sort.Direction sortDirection = Sort.Direction.DESC;
        
        if (sortParams.length > 1 && "asc".equalsIgnoreCase(sortParams[1])) {
            sortDirection = Sort.Direction.ASC;
        }
        
        return PageRequest.of(page, size, Sort.by(sortDirection, sortField));
    }
}
