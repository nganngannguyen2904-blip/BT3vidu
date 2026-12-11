package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.UserService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ProductRepository productRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> findAll(String keyword, int page, int size) {
        String kw = keyword == null ? "" : keyword.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by(Sort.Direction.DESC, "id"));
        Page<User> result = kw.isEmpty()
                ? userRepository.findAll(pageable)
                : userRepository.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(kw, kw, pageable);
        return result.map(u -> {
            UserDTO dto = userMapper.toDto(u);
            dto.setProductCount(productRepository.countByUserId(u.getId()));
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> findRecent(int limit) {
        return userRepository.findAll(
                PageRequest.of(0, Math.max(limit, 1), Sort.by(Sort.Direction.DESC, "id"))
        ).map(u -> {
            UserDTO dto = userMapper.toDto(u);
            dto.setProductCount(productRepository.countByUserId(u.getId()));
            return dto;
        }).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại."));
        UserDTO dto = userMapper.toDto(u);
        dto.setProductCount(productRepository.countByUserId(id));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findByEmail(String email) {
        User u = userRepository.findByEmailWithRole(email)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại."));
        UserDTO dto = userMapper.toDto(u);
        dto.setProductCount(productRepository.countByUserId(u.getId()));
        return dto;
    }

    @Override
    @Transactional
    public UserDTO create(UserDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã tồn tại.");
        }
        Role role = resolveRole(dto.getRoleId(), dto.getRoleName());
        User user = userMapper.toEntity(dto);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRole(role);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserDTO update(Long id, UserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại."));
        String email = dto.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã tồn tại.");
        }
        user.setEmail(email);
        user.setFullName(dto.getFullName().trim());
        user.setEnabled(dto.isEnabled());
        if (dto.getRoleId() != null || (dto.getRoleName() != null && !dto.getRoleName().isBlank())) {
            user.setRole(resolveRole(dto.getRoleId(), dto.getRoleName()));
        }
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void updateProfile(String email, String fullName) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại."));
        user.setFullName(fullName.trim());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword, String confirmPassword) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại."));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới tối thiểu 6 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (productRepository.countByUserId(id) > 0) {
            throw new IllegalArgumentException("Không thể xóa user đang có sản phẩm.");
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }

    private Role resolveRole(Long roleId, String roleName) {
        if (roleId != null) {
            return roleRepository.findById(roleId)
                    .orElseThrow(() -> new IllegalArgumentException("Role không tồn tại."));
        }
        String name = (roleName == null || roleName.isBlank()) ? "USER" : roleName;
        return roleRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new IllegalArgumentException("Role không tồn tại."));
    }
}
