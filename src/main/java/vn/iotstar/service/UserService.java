package vn.iotstar.service;

import org.springframework.data.domain.Page;
import vn.iotstar.dto.UserDTO;

import java.util.List;

public interface UserService {
    Page<UserDTO> findAll(String keyword, int page, int size);

    List<UserDTO> findRecent(int limit);

    UserDTO findById(Long id);

    UserDTO findByEmail(String email);

    UserDTO create(UserDTO dto);

    UserDTO update(Long id, UserDTO dto);

    void updateProfile(String email, String fullName);

    void changePassword(String email, String currentPassword, String newPassword, String confirmPassword);

    void delete(Long id);

    long countUsers();
}
