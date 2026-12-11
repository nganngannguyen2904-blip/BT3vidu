package vn.iotstar.service;

import vn.iotstar.dto.RegisterDTO;

public interface AuthService {
    void register(RegisterDTO dto);

    void resetPassword(String email, String newPassword, String confirmPassword);
}
