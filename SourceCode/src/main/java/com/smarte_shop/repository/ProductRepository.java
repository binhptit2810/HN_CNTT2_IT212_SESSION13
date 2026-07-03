package com.smarte_shop.repository;

import com.smarte_shop.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository cung cấp các thao tác truy vấn dữ liệu từ cơ sở dữ liệu cho thực thể {@link Product}.
 * Hỗ trợ các phương thức phân trang để đảm bảo hệ thống không quá tải RAM khi duyệt danh mục sản phẩm lớn.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Tìm kiếm và thực hiện khóa bản ghi sản phẩm bằng Khóa bi quan (Pessimistic Lock).
     * Ngăn chặn tình trạng Race Condition (bán quá số lượng tồn kho) khi nhiều luồng đặt hàng đồng thời.
     *
     * @param id ID sản phẩm cần khóa và tải dữ liệu.
     * @return Optional chứa thực thể Product đã được khóa.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    /**
     * Tìm kiếm và phân trang sản phẩm theo danh mục và trạng thái kinh doanh.
     * Thường dùng ở trang danh sách Điện thoại / Laptop của khách hàng.
     *
     * @param category Danh mục sản phẩm (ví dụ: Điện thoại, Laptop).
     * @param status   Trạng thái sản phẩm (ví dụ: ACTIVE).
     * @param pageable Cấu hình phân trang (số trang, kích thước trang, sắp xếp).
     * @return Trang (Page) sản phẩm phù hợp.
     */
    Page<Product> findByCategoryAndStatus(String category, String status, Pageable pageable);

    /**
     * Tìm kiếm và phân trang sản phẩm theo tên (không phân biệt hoa thường) và trạng thái.
     * Phục vụ chức năng tìm kiếm nâng cao (UC04).
     *
     * @param name     Từ khóa tìm kiếm trong tên sản phẩm.
     * @param status   Trạng thái sản phẩm (ví dụ: ACTIVE).
     * @param pageable Cấu hình phân trang.
     * @return Trang (Page) sản phẩm phù hợp.
     */
    Page<Product> findByNameContainingIgnoreCaseAndStatus(String name, String status, Pageable pageable);

    /**
     * Truy vấn danh sách các sản phẩm đang có số lượng tồn kho thấp hơn hoặc bằng mức cảnh báo cho phép.
     * Hỗ trợ cho Nhân viên kho kiểm soát hàng hóa và cấu hình cảnh báo tồn kho (UC10).
     *
     * @param threshold Ngưỡng số lượng tồn kho tối thiểu.
     * @return Danh sách sản phẩm sắp hết hàng.
     */
    @Query("SELECT p FROM Product p WHERE p.stock <= :threshold AND p.status = 'ACTIVE'")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);
}
