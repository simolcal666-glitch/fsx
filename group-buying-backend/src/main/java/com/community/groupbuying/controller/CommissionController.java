package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Commission;
import com.community.groupbuying.service.CommissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/commission")
@RequiredArgsConstructor
public class CommissionController {

    private final CommissionService commissionService;

    @GetMapping("/summary")
    public Result<Map<String, BigDecimal>> summary(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(commissionService.getCommissionSummary(userId));
    }

    @GetMapping("/list")
    public Result<IPage<Commission>> list(
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(commissionService.getUserCommissions(userId, type, page, size));
    }

    @PostMapping("/{commissionId}/withdraw")
    public Result<Void> withdraw(@PathVariable Long commissionId, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        commissionService.withdraw(userId, commissionId);
        return Result.success("提现成功", null);
    }

    // 保留原有接口（向后兼容）
    @GetMapping
    public Result<IPage<Commission>> legacyList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(commissionService.listByLeader(userId, page, size));
    }

    @GetMapping("/total")
    public Result<Map<String, Object>> total(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        BigDecimal total = commissionService.getTotalByLeader(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        return Result.success(data);
    }

    @PutMapping("/{id}/settle")
    public Result<Void> settle(@PathVariable Long id) {
        commissionService.settle(id);
        return Result.success("结算成功", null);
    }
}
