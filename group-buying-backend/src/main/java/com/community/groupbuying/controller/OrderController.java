package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Order> create(@RequestBody Map<String, Object> params, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();

        Long addressId = ((Number) params.get("addressId")).longValue();
        Long leaderId = params.get("leaderId") != null ? ((Number) params.get("leaderId")).longValue() : null;
        String pickupPoint = (String) params.get("pickupPoint");
        String remark = (String) params.get("remark");
        Long couponId = params.get("couponId") != null ? ((Number) params.get("couponId")).longValue() : null;

        Order order;
        if (params.get("cartIds") != null) {
            @SuppressWarnings("unchecked")
            List<Long> cartIds = ((List<Number>) params.get("cartIds")).stream().map(Number::longValue).toList();
            order = orderService.create(userId, cartIds, addressId, leaderId, pickupPoint, remark, couponId);
        } else {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
            order = orderService.createFromItems(userId, items, addressId, leaderId, pickupPoint, remark, couponId);
        }
        return Result.success("下单成功", order);
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.getById(id, userId));
    }

    @GetMapping("/my")
    public Result<IPage<Order>> myOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.pageByUserId(userId, page, size, status));
    }

    @PutMapping("/{id}/pay")
    public Result<Order> pay(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("支付成功", orderService.pay(id, userId));
    }

    @PutMapping("/{id}/accept")
    public Result<Order> accept(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("接单成功", orderService.accept(id, userId));
    }

    @PutMapping("/{id}/ship")
    public Result<Order> ship(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        String trackingNo = body != null ? body.get("trackingNo") : null;
        String trackingCompany = body != null ? body.get("trackingCompany") : null;
        return Result.success("发货成功", orderService.ship(id, userId, trackingNo, trackingCompany));
    }

    @PutMapping("/{id}/ready-pickup")
    public Result<Order> readyForPickup(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("已通知自提", orderService.readyForPickup(id, userId));
    }

    @PutMapping("/{id}/complete")
    public Result<Order> complete(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("订单已完成", orderService.complete(id, userId));
    }

    @PutMapping("/{id}/cancel")
    public Result<Order> cancel(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("取消订单成功", orderService.cancel(id, userId));
    }

    @PutMapping("/{id}/refund")
    public Result<Order> refund(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("退款申请已提交", orderService.refund(id, userId));
    }

    @PutMapping("/{id}/confirm-refund")
    public Result<Order> confirmRefund(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("退款已确认", orderService.confirmRefund(id, userId));
    }

    @PutMapping("/{id}/exchange")
    public Result<Order> applyExchange(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("换货申请已提交", orderService.applyExchange(id, userId));
    }

    @PutMapping("/{id}/confirm-exchange")
    public Result<Order> confirmExchange(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("换货已确认", orderService.confirmExchange(id, userId));
    }

    @PutMapping("/{id}/reject-exchange")
    public Result<Order> rejectExchange(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("已拒绝换货", orderService.rejectExchange(id, userId));
    }

    @GetMapping("/leader")
    public Result<IPage<Order>> leaderOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.pageByLeaderId(userId, page, size, status));
    }
}
