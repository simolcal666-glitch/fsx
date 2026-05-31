package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.entity.Order;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    Order create(Long userId, List<Long> cartIds, Long addressId, Long leaderId, String pickupPoint, String remark, Long couponId);
    Order createFromItems(Long userId, List<Map<String, Object>> items, Long addressId, Long leaderId, String pickupPoint, String remark, Long couponId);
    Order getById(Long id, Long userId);
    IPage<Order> pageByUserId(Long userId, int page, int size, Integer status);
    IPage<Order> pageByLeaderId(Long leaderId, int page, int size, Integer status);
    Order pay(Long id, Long userId);
    Order accept(Long id, Long leaderId);
    Order ship(Long id, Long leaderId, String trackingNo, String trackingCompany);
    Order readyForPickup(Long id, Long leaderId);
    Order complete(Long id, Long userId);
    Order cancel(Long id, Long userId);
    Order refund(Long id, Long userId);
    Order confirmRefund(Long id, Long adminId);
    Order applyExchange(Long id, Long userId);
    Order confirmExchange(Long id, Long userId);
    Order rejectExchange(Long id, Long userId);

    // 管理员专用（跳过 leaderId 校验）
    Order adminAccept(Long id);
    Order adminShip(Long id, String trackingNo, String trackingCompany);
    Order adminComplete(Long id);
    Order adminConfirmRefund(Long id);
}
