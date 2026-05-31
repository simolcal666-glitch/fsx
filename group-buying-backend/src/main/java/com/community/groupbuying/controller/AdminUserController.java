package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Role;
import com.community.groupbuying.entity.User;
import com.community.groupbuying.entity.UserRole;
import com.community.groupbuying.mapper.RoleMapper;
import com.community.groupbuying.mapper.UserMapper;
import com.community.groupbuying.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    @GetMapping("/list")
    public Result<IPage<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getNickname, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);

        IPage<User> userPage = userMapper.selectPage(new Page<>(page, size), wrapper);

        // 构建包含角色信息的返回数据
        List<Map<String, Object>> records = new ArrayList<>();
        for (User user : userPage.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("nickname", user.getNickname());
            map.put("phone", user.getPhone());
            map.put("email", user.getEmail());
            map.put("avatar", user.getAvatar());
            map.put("status", user.getStatus());
            map.put("createTime", user.getCreateTime());

            // 查询用户角色
            List<UserRole> userRoles = userRoleMapper.selectList(
                    new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId()));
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
            map.put("roles", roleNames);

            records.add(map);
        }

        IPage<Map<String, Object>> result = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        result.setRecords(records);
        return Result.success(result);
    }

    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        user.setUpdateTime(java.time.LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success(status == 1 ? "已启用" : "已禁用", null);
    }
}
