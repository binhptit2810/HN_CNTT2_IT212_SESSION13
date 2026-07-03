package com.smarte_shop.service;

import com.smarte_shop.dto.UserDTO;

/**
 * Interface cung cấp các dịch vụ nghiệp vụ liên quan đến tài khoản người dùng và phân quyền.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
public interface UserService {

    /**
     * Thực hiện đăng ký tài khoản khách hàng mới.
     * Kiểm tra tính duy nhất của Username/Email, mã hóa mật khẩu và gán quyền ROLE_CUSTOMER mặc định.
     *
     * @param createDTO Thông tin đăng ký tài khoản từ Client.
     * @return UserDTO.Response Thông tin tài khoản sau khi tạo thành công.
     */
    UserDTO.Response registerUser(UserDTO.Create createDTO);

    /**
     * Tra cứu chi tiết thông tin tài khoản người dùng theo ID.
     *
     * @param id ID người dùng cần tìm.
     * @return UserDTO.Response DTO chứa dữ liệu tài khoản đã phẳng hóa.
     */
    UserDTO.Response getUserById(Long id);

    /**
     * Cập nhật thông tin tài khoản và điều chỉnh phân quyền nhân sự nội bộ (Dành cho Quản lý).
     *
     * @param id        ID người dùng cần cập nhật.
     * @param updateDTO Dữ liệu cập nhật mới.
     * @return UserDTO.Response Thông tin tài khoản sau khi cập nhật.
     */
    UserDTO.Response updateUser(Long id, UserDTO.Update updateDTO);
}
