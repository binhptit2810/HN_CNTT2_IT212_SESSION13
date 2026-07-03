package com.smarte_shop.controller;

import com.smarte_shop.dto.UserDTO;
import com.smarte_shop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller cung cấp các API liên quan đến quản lý tài khoản và Đăng ký người dùng.
 * Tuân thủ chuẩn RESTful API, tự động ánh xạ phản hồi qua {@link ResponseEntity}.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Các API đăng ký tài khoản và cập nhật thông tin tài khoản người dùng")
public class UserController {

    private final UserService userService;

    /**
     * API Đăng ký tài khoản mới cho Khách hàng (ROLE_CUSTOMER).
     *
     * @param createDTO DTO chứa thông tin tài khoản đăng ký từ Client.
     * @return ResponseEntity chứa UserDTO.Response và trạng thái HTTP 201 Created.
     */
    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản mới", description = "Tạo mới tài khoản khách hàng, mã hóa mật khẩu bằng BCrypt và gán ROLE_CUSTOMER")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Tạo tài khoản thành công",
            content = @Content(schema = @Schema(implementation = UserDTO.Response.class))),
        @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ hoặc bị trùng Username/Email", content = @Content)
    })
    public ResponseEntity<UserDTO.Response> registerUser(@Valid @RequestBody UserDTO.Create createDTO) {
        UserDTO.Response response = userService.registerUser(createDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * API Tra cứu thông tin người dùng theo ID.
     *
     * @param id ID người dùng cần tra cứu.
     * @return ResponseEntity chứa UserDTO.Response và trạng thái HTTP 200 OK.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Tìm người dùng theo ID", description = "Tra cứu thông tin chi tiết của người dùng bằng mã định danh")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tìm thấy người dùng",
            content = @Content(schema = @Schema(implementation = UserDTO.Response.class))),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng", content = @Content)
    })
    public ResponseEntity<UserDTO.Response> getUserById(
            @Parameter(description = "ID của người dùng cần tìm", required = true)
            @PathVariable Long id) {
        UserDTO.Response response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * API Cập nhật thông tin tài khoản người dùng và gán quyền (Dành cho Quản lý / Admin).
     *
     * @param id        ID người dùng cần cập nhật.
     * @param updateDTO DTO chứa thông tin cập nhật mới.
     * @return ResponseEntity chứa UserDTO.Response và trạng thái HTTP 200 OK.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật tài khoản", description = "Cập nhật email, họ tên, điện thoại, trạng thái và cập nhật lại vai trò (RBAC)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cập nhật tài khoản thành công",
            content = @Content(schema = @Schema(implementation = UserDTO.Response.class))),
        @ApiResponse(responseCode = "400", description = "Dữ liệu cập nhật không hợp lệ", content = @Content),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng", content = @Content)
    })
    public ResponseEntity<UserDTO.Response> updateUser(
            @Parameter(description = "ID người dùng cần sửa đổi", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UserDTO.Update updateDTO) {
        UserDTO.Response response = userService.updateUser(id, updateDTO);
        return ResponseEntity.ok(response);
    }
}
