package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.GroupOrderRequest;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.service.GroupOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/group")
@RequiredArgsConstructor
public class GroupOrderController {

    private final GroupOrderService groupOrderService;

    @GetMapping("/product/{productId}")
    public Result<List<Map<String, Object>>> getProductGroups(
            @PathVariable Long productId,
            @RequestParam(required = false) Long activityId) {
        return Result.success(groupOrderService.getActiveGroups(productId, activityId));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(groupOrderService.getGroupDetail(id));
    }

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@RequestBody GroupOrderRequest req, Authentication auth) {
        Long userId = getUserId(auth);
        Map<String, Object> result = groupOrderService.createGroup(
                userId, req.getActivityId(), req.getProductId(),
                req.getQuantity() != null ? req.getQuantity() : 1,
                req.getAddressId(), req.getLeaderId(),
                req.getPickupPoint(), req.getRemark());
        return Result.success("开团成功", result);
    }

    @PostMapping("/{id}/join")
    public Result<Map<String, Object>> join(@PathVariable Long id,
                                            @RequestBody GroupOrderRequest req,
                                            Authentication auth) {
        Long userId = getUserId(auth);
        Map<String, Object> result = groupOrderService.joinGroup(
                userId, id,
                req.getQuantity() != null ? req.getQuantity() : 1,
                req.getAddressId(), req.getRemark());
        return Result.success("参团成功", result);
    }

    @GetMapping("/my")
    public Result<IPage<Map<String, Object>>> myGroups(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        Long userId = getUserId(auth);
        return Result.success(groupOrderService.getMyGroupOrders(userId, page, size));
    }

    private Long getUserId(Authentication auth) {
        // JwtAuthenticationFilter sets userId as principal
        Object principal = auth.getPrincipal();
        if (principal instanceof Long) {
            return (Long) principal;
        }
        return Long.parseLong(principal.toString());
    }
}
