package com.smarte_shop.service;

import com.smarte_shop.dto.ProductDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface cung cấp các nghiệp vụ liên quan đến quản lý danh mục và thông tin Sản phẩm.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public interface ProductService {

    /**
     * Tạo mới sản phẩm trong danh mục bán (Dành cho Nhân viên kho / Quản lý).
     *
     * @param createDTO Thông tin sản phẩm mới.
     * @return ProductDTO.Response Sản phẩm đã lưu.
     */
    ProductDTO.Response createProduct(ProductDTO.Create createDTO);

    /**
     * Cập nhật thông tin chi tiết của sản phẩm hiện có.
     *
     * @param id        ID sản phẩm cần sửa.
     * @param updateDTO Dữ liệu cập nhật mới.
     * @return ProductDTO.Response Sản phẩm sau khi sửa đổi.
     */
    ProductDTO.Response updateProduct(Long id, ProductDTO.Update updateDTO);

    /**
     * Tra cứu thông tin chi tiết một sản phẩm theo ID.
     *
     * @param id ID sản phẩm.
     * @return ProductDTO.Response Chi tiết sản phẩm.
     */
    ProductDTO.Response getProductById(Long id);

    /**
     * Lấy danh sách sản phẩm phân trang theo danh mục (Điện thoại, Laptop).
     * Phục vụ luồng duyệt danh mục sản phẩm của khách hàng (UC03).
     *
     * @param category Tên danh mục.
     * @param pageable Tham số cấu hình phân trang.
     * @return Page chứa các sản phẩm thuộc danh mục.
     */
    Page<ProductDTO.Response> getProductsByCategory(String category, Pageable pageable);

    /**
     * Tìm kiếm sản phẩm phân trang theo từ khóa tên sản phẩm.
     * Phục vụ luồng tìm kiếm nâng cao (UC04).
     *
     * @param query    Từ khóa tìm kiếm.
     * @param pageable Cấu hình phân trang.
     * @return Page chứa kết quả tìm kiếm.
     */
    Page<ProductDTO.Response> searchProducts(String query, Pageable pageable);
}
