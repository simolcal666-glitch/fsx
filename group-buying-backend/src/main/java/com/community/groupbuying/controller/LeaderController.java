package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.groupbuying.dto.LeaderApplyRequest;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.LeaderInfo;
import com.community.groupbuying.entity.User;
import com.community.groupbuying.mapper.LeaderInfoMapper;
import com.community.groupbuying.mapper.UserMapper;
import com.community.groupbuying.service.LeaderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/leader")
@RequiredArgsConstructor
public class LeaderController {

    private final LeaderService leaderService;
    private final LeaderInfoMapper leaderInfoMapper;
    private final UserMapper userMapper;

    @PostMapping("/apply")
    public Result<LeaderInfo> apply(
            @Valid @RequestBody LeaderApplyRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        LeaderInfo leader = leaderService.apply(request, userId);
        return Result.success("申请提交成功，请等待审核", leader);
    }

    @GetMapping("/status")
    public Result<LeaderInfo> getStatus(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(leaderService.getByUserId(userId));
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> listApproved() {
        List<LeaderInfo> leaders = leaderInfoMapper.selectList(
                new LambdaQueryWrapper<LeaderInfo>().eq(LeaderInfo::getStatus, 1));
        List<Map<String, Object>> result = new ArrayList<>();
        for (LeaderInfo li : leaders) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", li.getId());
            map.put("userId", li.getUserId());
            map.put("realName", li.getRealName());
            map.put("communityName", li.getCommunityName());
            map.put("address", li.getAddress());
            User user = userMapper.selectById(li.getUserId());
            map.put("nickname", user != null ? (user.getNickname() != null ? user.getNickname() : user.getUsername()) : "");
            result.add(map);
        }
        return Result.success(result);
    }
}
