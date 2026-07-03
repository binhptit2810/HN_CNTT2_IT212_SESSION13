package com.smarte_shop.service.impl;

import com.smarte_shop.dto.RoleDTO;
import com.smarte_shop.dto.UserDTO;
import com.smarte_shop.entity.Role;
import com.smarte_shop.entity.User;
import com.smarte_shop.exception.BusinessException;
import com.smarte_shop.exception.ResourceNotFoundException;
import com.smarte_shop.repository.RoleRepository;
import com.smarte_shop.repository.UserRepository;
import com.smarte_shop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Lớp triển khai các nghiệp vụ của {@link UserService}.
 * Sử dụng {@link Transactional} để quản lý các giao dịch cơ sở dữ liệu.
 *
 * @author Senior Backend Developer
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDTO.Response registerUser(UserDTO.Create createDTO) {
        if (userRepository.existsByUsername(createDTO.username())) {
            throw new BusinessException("Tên tài khoản '" + createDTO.username() + "' đã tồn tại trên hệ thống");
        }
        if (userRepository.existsByEmail(createDTO.email())) {
            throw new BusinessException("Địa chỉ Email '" + createDTO.email() + "' đã được sử dụng");
        }

        Set<Role> roles = new HashSet<>();
        for (Long roleId : createDTO.roleIds()) {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò với ID: " + roleId));
            roles.add(role);
        }

        if (roles.isEmpty()) {
            Role defaultRole = roleRepository.findByName("ROLE_CUSTOMER")
                    .orElseThrow(() -> new BusinessException("Hệ thống chưa cấu hình vai trò mặc định ROLE_CUSTOMER"));
            roles.add(defaultRole);
        }

        User user = User.builder()
                .username(createDTO.username())
                .email(createDTO.email())
                .password(passwordEncoder.encode(createDTO.password()))
                .fullName(createDTO.fullName())
                .phone(createDTO.phone())
                .status("ACTIVE")
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO.Response getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + id));
        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserDTO.Response updateUser(Long id, UserDTO.Update updateDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + id));

        if (!user.getEmail().equalsIgnoreCase(updateDTO.email()) && userRepository.existsByEmail(updateDTO.email())) {
            throw new BusinessException("Địa chỉ Email '" + updateDTO.email() + "' đã được sử dụng bởi tài khoản khác");
        }

        Set<Role> roles = new HashSet<>();
        for (Long roleId : updateDTO.roleIds()) {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò với ID: " + roleId));
            roles.add(role);
        }

        user.setEmail(updateDTO.email());
        user.setFullName(updateDTO.fullName());
        user.setPhone(updateDTO.phone());
        user.setStatus(updateDTO.status());
        user.setRoles(roles);

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    private UserDTO.Response mapToResponse(User user) {
        Set<RoleDTO.Response> roleResponses = user.getRoles().stream()
                .map(role -> new RoleDTO.Response(role.getId(), role.getName()))
                .collect(Collectors.toSet());

        return new UserDTO.Response(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getStatus(),
                roleResponses,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
