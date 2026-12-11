package vn.iotstar.service;

import org.springframework.data.domain.Page;
import vn.iotstar.dto.*;

public interface UserService {
    UserDTO findById(Long id);

    Page<UserDTO> findAll(String keyword, int page, int size);

    UserDTO create(UserDTO dto);

    UserDTO update(Long id, UserDTO dto);

    void delete(Long id);

    long countUsers();

    void register(RegisterDTO dto, String avatarPath);

    ProfileDTO getProfile(Long userId);

    UserDTO updateProfile(Long userId, ProfileDTO dto, String avatarPath);

    void changePassword(Long userId, ChangePasswordDTO dto);
}
