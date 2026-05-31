package com.community.groupbuying.service;

import com.community.groupbuying.dto.LoginRequest;
import com.community.groupbuying.dto.LoginResponse;
import com.community.groupbuying.dto.RegisterRequest;
import com.community.groupbuying.entity.Role;

import java.util.List;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
    List<Role> getUserRoles(Long userId);
    void changePassword(Long userId, String oldPassword, String newPassword);
}
