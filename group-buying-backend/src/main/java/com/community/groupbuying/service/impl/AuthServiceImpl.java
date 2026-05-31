package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.groupbuying.dto.LoginRequest;
import com.community.groupbuying.dto.LoginResponse;
import com.community.groupbuying.dto.RegisterRequest;
import com.community.groupbuying.entity.Role;
import com.community.groupbuying.entity.User;
import com.community.groupbuying.entity.UserRole;
import com.community.groupbuying.mapper.RoleMapper;
import com.community.groupbuying.mapper.UserMapper;
import com.community.groupbuying.mapper.UserRoleMapper;
import com.community.groupbuying.service.AuthService;
import com.community.groupbuying.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername())
        );

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        List<String> roleNames = getUserRoleNames(user.getId());
        String token = jwtUtil.generateToken(user.getId(), roleNames);

        return LoginResponse.of(token, user.getId(), user.getUsername(), user.getNickname(), roleNames);
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername())
        );

        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);

        // 分配消费者角色
        Role userRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getName, "消费者")
        );
        if (userRole != null) {
            UserRole ur = new UserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(userRole.getId());
            ur.setCreateTime(LocalDateTime.now());
            userRoleMapper.insert(ur);
        }

        String token = jwtUtil.generateToken(user.getId(), List.of("USER"));
        return LoginResponse.of(token, user.getId(), user.getUsername(), user.getNickname(), List.of("USER"));
    }

    @Override
    public List<Role> getUserRoles(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        List<Role> roles = new ArrayList<>();
        for (UserRole ur : userRoles) {
            Role role = roleMapper.selectById(ur.getRoleId());
            if (role != null) {
                roles.add(role);
            }
        }
        return roles;
    }

    private String getPrimaryRole(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        for (UserRole ur : userRoles) {
            Role role = roleMapper.selectById(ur.getRoleId());
            if (role != null) {
                if ("管理员".equals(role.getName())) return "ADMIN";
                if ("团长".equals(role.getName())) return "LEADER";
                if ("供应商".equals(role.getName())) return "SUPPLIER";
            }
        }
        return "USER";
    }

    public List<String> getUserRoleNames(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        List<String> roleNames = new ArrayList<>();
        for (UserRole ur : userRoles) {
            Role role = roleMapper.selectById(ur.getRoleId());
            if (role != null) {
                if ("管理员".equals(role.getName())) roleNames.add("ADMIN");
                else if ("团长".equals(role.getName())) roleNames.add("LEADER");
                else if ("供应商".equals(role.getName())) roleNames.add("SUPPLIER");
                else roleNames.add("USER");
            }
        }
        if (roleNames.isEmpty()) roleNames.add("USER");
        return roleNames;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
}
