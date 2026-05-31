package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.groupbuying.dto.LeaderApplyRequest;
import com.community.groupbuying.entity.LeaderInfo;
import com.community.groupbuying.entity.Role;
import com.community.groupbuying.entity.UserRole;
import com.community.groupbuying.mapper.LeaderInfoMapper;
import com.community.groupbuying.mapper.RoleMapper;
import com.community.groupbuying.mapper.UserRoleMapper;
import com.community.groupbuying.service.LeaderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LeaderServiceImpl extends ServiceImpl<LeaderInfoMapper, LeaderInfo> implements LeaderService {

    private final LeaderInfoMapper leaderInfoMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    @Override
    @Transactional
    public LeaderInfo apply(LeaderApplyRequest request, Long userId) {
        // Check if already applied
        LeaderInfo existing = leaderInfoMapper.selectOne(
                new LambdaQueryWrapper<LeaderInfo>()
                        .eq(LeaderInfo::getUserId, userId)
                        .in(LeaderInfo::getStatus, 0, 1)
        );

        if (existing != null) {
            throw new RuntimeException("您已提交过申请，请勿重复提交");
        }

        LeaderInfo leader = new LeaderInfo();
        leader.setUserId(userId);
        leader.setRealName(request.getRealName());
        leader.setIdCard(request.getIdCard());
        leader.setCommunityName(request.getCommunityName());
        leader.setAddress(request.getAddress());
        leader.setReason(request.getReason());
        leader.setCommissionRate(new BigDecimal("0.05"));
        leader.setStatus(0);
        leader.setApplyTime(LocalDateTime.now());
        leader.setCreateTime(LocalDateTime.now());
        leader.setUpdateTime(LocalDateTime.now());

        leaderInfoMapper.insert(leader);
        return leader;
    }

    @Override
    @Transactional
    public LeaderInfo audit(Long leaderId, Integer status, String rejectReason) {
        LeaderInfo leader = leaderInfoMapper.selectById(leaderId);
        if (leader == null) {
            throw new RuntimeException("申请记录不存在");
        }

        if (leader.getStatus() != 0) {
            throw new RuntimeException("该申请已审核");
        }

        leader.setStatus(status);
        leader.setRejectReason(rejectReason);
        leader.setAuditTime(LocalDateTime.now());
        leader.setUpdateTime(LocalDateTime.now());
        leaderInfoMapper.updateById(leader);

        // If approved, assign leader role to user
        if (status == 1) {
            Role leaderRole = roleMapper.selectOne(
                    new LambdaQueryWrapper<Role>().eq(Role::getName, "团长")
            );
            if (leaderRole != null) {
                // Check if user already has this role
                Long count = userRoleMapper.selectCount(
                        new LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, leader.getUserId())
                                .eq(UserRole::getRoleId, leaderRole.getId())
                );
                if (count == 0) {
                    UserRole userRole = new UserRole();
                    userRole.setUserId(leader.getUserId());
                    userRole.setRoleId(leaderRole.getId());
                    userRole.setCreateTime(LocalDateTime.now());
                    userRoleMapper.insert(userRole);
                }
            }
        }

        return leader;
    }

    @Override
    public LeaderInfo getByUserId(Long userId) {
        return leaderInfoMapper.selectOne(
                new LambdaQueryWrapper<LeaderInfo>()
                        .eq(LeaderInfo::getUserId, userId)
                        .orderByDesc(LeaderInfo::getCreateTime)
                        .last("LIMIT 1")
        );
    }
}
