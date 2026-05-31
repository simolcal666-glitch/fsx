package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.entity.GroupOrder;

import java.util.List;
import java.util.Map;

public interface GroupOrderService extends IService<GroupOrder> {
    Map<String, Object> createGroup(Long userId, Long activityId, Long productId,
                                    Integer quantity, Long addressId, Long leaderId,
                                    String pickupPoint, String remark);

    Map<String, Object> joinGroup(Long userId, Long groupOrderId, Integer quantity,
                                  Long addressId, String remark);

    Map<String, Object> getGroupDetail(Long groupOrderId);

    List<Map<String, Object>> getActiveGroups(Long productId, Long activityId);

    IPage<Map<String, Object>> getMyGroupOrders(Long userId, int page, int size);

    void processExpiredGroups();
}
