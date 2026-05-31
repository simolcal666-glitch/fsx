package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.entity.OrderItem;
import com.community.groupbuying.mapper.OrderItemMapper;
import com.community.groupbuying.mapper.OrderMapper;
import com.community.groupbuying.mapper.UserMapper;
import com.community.groupbuying.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.community.groupbuying.service.OrderService;
import java.util.*;

@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final OrderService orderService;

    @GetMapping("/list")
    public Result<IPage<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(Order::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);

        IPage<Order> orderPage = orderMapper.selectPage(new Page<>(page, size), wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (Order order : orderPage.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("userId", order.getUserId());
            map.put("totalAmount", order.getTotalAmount());
            map.put("payAmount", order.getPayAmount());
            map.put("status", order.getStatus());
            map.put("receiverName", order.getReceiverName());
            map.put("receiverPhone", order.getReceiverPhone());
            map.put("receiverAddress", order.getReceiverAddress());
            map.put("remark", order.getRemark());
            map.put("createdAt", order.getCreatedAt());

            // 查询用户名
            User user = userMapper.selectById(order.getUserId());
            map.put("userName", user != null ? (user.getNickname() != null ? user.getNickname() : user.getUsername()) : "未知");

            // 查询订单项
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            map.put("items", items);

            records.add(map);
        }

        IPage<Map<String, Object>> result = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        result.setRecords(records);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNo", order.getOrderNo());
        map.put("userId", order.getUserId());
        map.put("totalAmount", order.getTotalAmount());
        map.put("payAmount", order.getPayAmount());
        map.put("status", order.getStatus());
        map.put("receiverName", order.getReceiverName());
        map.put("receiverPhone", order.getReceiverPhone());
        map.put("receiverAddress", order.getReceiverAddress());
        map.put("remark", order.getRemark());
        map.put("payTime", order.getPayTime());
        map.put("createdAt", order.getCreatedAt());

        User user = userMapper.selectById(order.getUserId());
        map.put("userName", user != null ? (user.getNickname() != null ? user.getNickname() : user.getUsername()) : "未知");

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        map.put("items", items);

        Map<String, String> address = new HashMap<>();
        address.put("name", order.getReceiverName());
        address.put("phone", order.getReceiverPhone());
        address.put("detail", order.getReceiverAddress());
        map.put("address", address);

        if (order.getPayTime() != null) {
            Map<String, Object> payInfo = new HashMap<>();
            payInfo.put("payTime", order.getPayTime());
            payInfo.put("method", "模拟支付");
            map.put("payInfo", payInfo);
        }

        return Result.success(map);
    }

    @PutMapping("/{id}/accept")
    public Result<Order> accept(@PathVariable Long id) {
        return Result.success("接单成功", orderService.adminAccept(id));
    }

    @PutMapping("/{id}/ship")
    public Result<Order> ship(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String trackingNo = body != null ? body.get("trackingNo") : null;
        String trackingCompany = body != null ? body.get("trackingCompany") : null;
        return Result.success("发货成功", orderService.adminShip(id, trackingNo, trackingCompany));
    }

    @PutMapping("/{id}/complete")
    public Result<Order> complete(@PathVariable Long id) {
        return Result.success("订单已完成", orderService.adminComplete(id));
    }

    @PutMapping("/{id}/confirm-refund")
    public Result<Order> confirmRefund(@PathVariable Long id) {
        return Result.success("退款已确认", orderService.adminConfirmRefund(id));
    }
}
