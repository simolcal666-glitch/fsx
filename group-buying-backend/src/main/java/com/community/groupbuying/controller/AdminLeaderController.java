package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.LeaderInfo;
import com.community.groupbuying.mapper.LeaderInfoMapper;
import com.community.groupbuying.service.LeaderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/leader")
@RequiredArgsConstructor
public class AdminLeaderController {

    private final LeaderService leaderService;
    private final LeaderInfoMapper leaderInfoMapper;

    @GetMapping("/list")
    public Result<IPage<LeaderInfo>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<LeaderInfo> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(LeaderInfo::getStatus, status);
        }
        wrapper.orderByDesc(LeaderInfo::getCreateTime);

        IPage<LeaderInfo> result = leaderInfoMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(result);
    }

    @PutMapping("/audit/{id}")
    public Result<LeaderInfo> audit(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String rejectReason) {
        LeaderInfo leader = leaderService.audit(id, status, rejectReason);
        return Result.success(status == 1 ? "审核通过" : "审核拒绝", leader);
    }
}
