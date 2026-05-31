package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Coupon;
import com.community.groupbuying.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    // ===== 用户端 =====

    /** 可领取的优惠券列表（状态=1 且未过期） */
    @GetMapping("/available")
    public Result<IPage<Coupon>> available(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(couponService.list(page, size, 1));
    }

    /** 领取优惠券 */
    @PostMapping("/{id}/claim")
    public Result<Void> claim(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        couponService.claim(userId, id);
        return Result.success("领取成功", null);
    }

    /** 我的优惠券 */
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> myCoupons(
            @RequestParam(required = false) Integer status,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(couponService.getMyCoupons(userId, status));
    }

    /** 订单可用的最优优惠券 */
    @GetMapping("/best")
    public Result<Map<String, Object>> bestCoupon(
            @RequestParam Long orderAmount,
            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(couponService.getAvailableCoupon(userId, orderAmount));
    }

    // ===== 管理端 =====

    @GetMapping("/admin/list")
    public Result<IPage<Coupon>> adminList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        return Result.success(couponService.list(page, size, status));
    }

    @PostMapping("/admin/create")
    public Result<Coupon> create(@RequestBody Coupon coupon) {
        return Result.success(couponService.create(coupon));
    }

    @PutMapping("/admin/{id}")
    public Result<Coupon> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        return Result.success(couponService.update(id, coupon));
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        couponService.delete(id);
        return Result.success("删除成功", null);
    }
}
