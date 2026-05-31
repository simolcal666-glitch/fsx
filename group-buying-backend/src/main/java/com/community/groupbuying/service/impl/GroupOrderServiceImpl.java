package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.groupbuying.entity.*;
import com.community.groupbuying.mapper.*;
import com.community.groupbuying.service.GroupOrderService;
import com.community.groupbuying.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupOrderServiceImpl extends ServiceImpl<GroupOrderMapper, GroupOrder> implements GroupOrderService {

    private final GroupOrderMapper groupOrderMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final ActivityMapper activityMapper;
    private final ActivityProductMapper activityProductMapper;
    private final UserMapper userMapper;
    private final NotificationMapper notificationMapper;
    private final PaymentService paymentService;

    @Override
    @Transactional
    public Map<String, Object> createGroup(Long userId, Long activityId, Long productId,
                                           Integer quantity, Long addressId, Long leaderId,
                                           String pickupPoint, String remark) {
        // 校验活动
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getStatus() != 1 || activity.getType() != 2) {
            throw new RuntimeException("拼团活动不存在或已结束");
        }
        if (activity.getStartTime() != null && activity.getEndTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(activity.getStartTime()) || now.isAfter(activity.getEndTime())) {
                throw new RuntimeException("拼团活动未在进行中");
            }
        }

        // 校验商品在活动中
        ActivityProduct ap = activityProductMapper.selectOne(
                new LambdaQueryWrapper<ActivityProduct>()
                        .eq(ActivityProduct::getActivityId, activityId)
                        .eq(ActivityProduct::getProductId, productId));
        if (ap == null) {
            throw new RuntimeException("该商品不在此拼团活动中");
        }

        // 校验地址
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }

        // 校验商品和库存
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }

        // 创建拼团订单
        int groupSize = activity.getGroupSize() != null ? activity.getGroupSize() : 2;
        int timeoutHours = activity.getGroupTimeoutHours() != null ? activity.getGroupTimeoutHours() : 24;

        GroupOrder groupOrder = new GroupOrder();
        groupOrder.setGroupNo(generateGroupNo());
        groupOrder.setActivityId(activityId);
        groupOrder.setProductId(productId);
        groupOrder.setCreatorId(userId);
        groupOrder.setLeaderId(leaderId);
        groupOrder.setTargetCount(groupSize);
        groupOrder.setCurrentCount(1);
        groupOrder.setStatus(0);
        groupOrder.setExpireTime(LocalDateTime.now().plusHours(timeoutHours));
        groupOrder.setCreateTime(LocalDateTime.now());
        groupOrder.setUpdateTime(LocalDateTime.now());
        groupOrderMapper.insert(groupOrder);

        // 创建订单
        BigDecimal unitPrice = ap.getActivityPrice() != null ? ap.getActivityPrice() : product.getGroupPrice();
        BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(quantity));

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setLeaderId(leaderId);
        order.setGroupOrderId(groupOrder.getId());
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setPickupPoint(pickupPoint);
        order.setRemark(remark);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        // 创建订单项 + 扣库存
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getMainImage());
        item.setPrice(unitPrice);
        item.setQuantity(quantity);
        item.setTotalPrice(totalAmount);
        item.setCreateTime(LocalDateTime.now());
        orderItemMapper.insert(item);

        product.setStock(product.getStock() - quantity);
        product.setSales(product.getSales() + quantity);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);

        // 模拟支付
        paymentService.pay(order.getId(), 1);

        return buildGroupDetail(groupOrder);
    }

    @Override
    @Transactional
    public Map<String, Object> joinGroup(Long userId, Long groupOrderId, Integer quantity,
                                         Long addressId, String remark) {
        GroupOrder groupOrder = groupOrderMapper.selectById(groupOrderId);
        if (groupOrder == null) {
            throw new RuntimeException("拼团不存在");
        }
        if (groupOrder.getStatus() != 0) {
            throw new RuntimeException("拼团已结束");
        }
        if (groupOrder.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("拼团已过期");
        }
        if (groupOrder.getCurrentCount() >= groupOrder.getTargetCount()) {
            throw new RuntimeException("拼团已满");
        }

        // 检查是否已参与
        Long existCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getGroupOrderId, groupOrderId)
                        .eq(Order::getUserId, userId)
                        .ne(Order::getStatus, 6)
                        .ne(Order::getStatus, 8));
        if (existCount > 0) {
            throw new RuntimeException("您已参与此拼团");
        }

        // 校验地址
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }

        // 校验商品和库存
        Product product = productMapper.selectById(groupOrder.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }

        // 获取活动价格
        ActivityProduct ap = activityProductMapper.selectOne(
                new LambdaQueryWrapper<ActivityProduct>()
                        .eq(ActivityProduct::getActivityId, groupOrder.getActivityId())
                        .eq(ActivityProduct::getProductId, groupOrder.getProductId()));
        BigDecimal unitPrice = (ap != null && ap.getActivityPrice() != null) ? ap.getActivityPrice() : product.getGroupPrice();
        BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(quantity));

        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setLeaderId(groupOrder.getLeaderId());
        order.setGroupOrderId(groupOrderId);
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setPickupPoint(groupOrder.getLeaderId() != null ? null : null);
        order.setRemark(remark);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        // 创建订单项 + 扣库存
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getMainImage());
        item.setPrice(unitPrice);
        item.setQuantity(quantity);
        item.setTotalPrice(totalAmount);
        item.setCreateTime(LocalDateTime.now());
        orderItemMapper.insert(item);

        product.setStock(product.getStock() - quantity);
        product.setSales(product.getSales() + quantity);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);

        // 模拟支付
        paymentService.pay(order.getId(), 1);

        // 原子递增人数
        boolean updated = groupOrderMapper.update(null,
                new LambdaUpdateWrapper<GroupOrder>()
                        .eq(GroupOrder::getId, groupOrderId)
                        .eq(GroupOrder::getStatus, 0)
                        .lt(GroupOrder::getCurrentCount, groupOrder.getTargetCount())
                        .setSql("current_count = current_count + 1")) > 0;

        if (!updated) {
            throw new RuntimeException("拼团已满或已结束");
        }

        // 检查是否成团
        GroupOrder refreshed = groupOrderMapper.selectById(groupOrderId);
        if (refreshed.getCurrentCount() >= refreshed.getTargetCount()) {
            completeGroup(refreshed);
        }

        return buildGroupDetail(groupOrderMapper.selectById(groupOrderId));
    }

    private void completeGroup(GroupOrder groupOrder) {
        groupOrder.setStatus(1);
        groupOrder.setSuccessTime(LocalDateTime.now());
        groupOrder.setUpdateTime(LocalDateTime.now());
        groupOrderMapper.updateById(groupOrder);

        // 更新活动使用次数
        Activity activity = activityMapper.selectById(groupOrder.getActivityId());
        if (activity != null) {
            activity.setUsedCount(activity.getUsedCount() != null ? activity.getUsedCount() + 1 : 1);
            activityMapper.updateById(activity);
        }

        // 通知所有成员
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getGroupOrderId, groupOrder.getId())
                        .eq(Order::getStatus, 1));
        for (Order o : orders) {
            sendNotification(o.getUserId(), "拼团成功", "您参与的拼团已成功成团，商品将尽快发货！", 3, groupOrder.getId());
        }
    }

    @Override
    public Map<String, Object> getGroupDetail(Long groupOrderId) {
        GroupOrder groupOrder = groupOrderMapper.selectById(groupOrderId);
        if (groupOrder == null) {
            throw new RuntimeException("拼团不存在");
        }
        return buildGroupDetail(groupOrder);
    }

    @Override
    public List<Map<String, Object>> getActiveGroups(Long productId, Long activityId) {
        LambdaQueryWrapper<GroupOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupOrder::getStatus, 0);
        if (productId != null) {
            wrapper.eq(GroupOrder::getProductId, productId);
        }
        if (activityId != null) {
            wrapper.eq(GroupOrder::getActivityId, activityId);
        }
        wrapper.gt(GroupOrder::getExpireTime, LocalDateTime.now());
        wrapper.orderByDesc(GroupOrder::getCreateTime);
        wrapper.last("LIMIT 20");

        List<GroupOrder> groups = groupOrderMapper.selectList(wrapper);
        return groups.stream().map(this::buildGroupDetail).collect(Collectors.toList());
    }

    @Override
    public IPage<Map<String, Object>> getMyGroupOrders(Long userId, int page, int size) {
        // 查出该用户所有拼团关联的订单
        List<Order> userOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .isNotNull(Order::getGroupOrderId)
                        .ne(Order::getStatus, 6)
                        .ne(Order::getStatus, 8));

        if (userOrders.isEmpty()) {
            return new Page<>(page, size);
        }

        Set<Long> groupIds = userOrders.stream()
                .map(Order::getGroupOrderId)
                .collect(Collectors.toSet());

        List<GroupOrder> groups = groupOrderMapper.selectBatchIds(groupIds);
        groups.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));

        List<Map<String, Object>> records = groups.stream()
                .map(this::buildGroupDetail)
                .collect(Collectors.toList());

        Page<Map<String, Object>> result = new Page<>(page, size, records.size());
        int from = (page - 1) * size;
        int to = Math.min(from + size, records.size());
        result.setRecords(from < records.size() ? records.subList(from, to) : Collections.emptyList());
        return result;
    }

    @Override
    @Transactional
    public void processExpiredGroups() {
        List<GroupOrder> expired = groupOrderMapper.selectList(
                new LambdaQueryWrapper<GroupOrder>()
                        .eq(GroupOrder::getStatus, 0)
                        .lt(GroupOrder::getExpireTime, LocalDateTime.now()));

        for (GroupOrder group : expired) {
            group.setStatus(2);
            group.setFailTime(LocalDateTime.now());
            group.setUpdateTime(LocalDateTime.now());
            groupOrderMapper.updateById(group);

            // 退款所有已支付订单
            List<Order> orders = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>()
                            .eq(Order::getGroupOrderId, group.getId())
                            .eq(Order::getStatus, 1));
            for (Order order : orders) {
                try {
                    paymentService.refund(order.getId());
                } catch (Exception ignored) {
                }
                sendNotification(order.getUserId(), "拼团失败", "您参与的拼团未在规定时间内成团，款项已退回。", 3, group.getId());
            }
        }
    }

    private Map<String, Object> buildGroupDetail(GroupOrder group) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", group.getId());
        map.put("groupNo", group.getGroupNo());
        map.put("activityId", group.getActivityId());
        map.put("productId", group.getProductId());
        map.put("creatorId", group.getCreatorId());
        map.put("leaderId", group.getLeaderId());
        map.put("targetCount", group.getTargetCount());
        map.put("currentCount", group.getCurrentCount());
        map.put("status", group.getStatus());
        map.put("expireTime", group.getExpireTime());
        map.put("successTime", group.getSuccessTime());
        map.put("createTime", group.getCreateTime());

        // 商品信息
        Product product = productMapper.selectById(group.getProductId());
        if (product != null) {
            map.put("productName", product.getName());
            map.put("productImage", product.getMainImage());
            map.put("groupPrice", product.getGroupPrice());
        }

        // 活动信息
        Activity activity = activityMapper.selectById(group.getActivityId());
        if (activity != null) {
            map.put("activityName", activity.getName());
            // 活动价格
            ActivityProduct ap = activityProductMapper.selectOne(
                    new LambdaQueryWrapper<ActivityProduct>()
                            .eq(ActivityProduct::getActivityId, group.getActivityId())
                            .eq(ActivityProduct::getProductId, group.getProductId()));
            if (ap != null && ap.getActivityPrice() != null) {
                map.put("activityPrice", ap.getActivityPrice());
            }
        }

        // 成员列表
        List<Order> memberOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getGroupOrderId, group.getId())
                        .ne(Order::getStatus, 6)
                        .ne(Order::getStatus, 8)
                        .orderByAsc(Order::getCreatedAt));
        List<Map<String, Object>> members = new ArrayList<>();
        for (Order o : memberOrders) {
            Map<String, Object> member = new HashMap<>();
            member.put("userId", o.getUserId());
            member.put("orderId", o.getId());
            member.put("orderStatus", o.getStatus());
            User user = userMapper.selectById(o.getUserId());
            if (user != null) {
                member.put("nickname", user.getNickname());
                member.put("avatar", user.getAvatar());
            }
            members.add(member);
        }
        map.put("members", members);

        return map;
    }

    private void sendNotification(Long userId, String title, String content, Integer type, Long relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setIsRead(0);
        notification.setRelatedId(relatedId);
        notification.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    private String generateGroupNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "G" + timestamp + random;
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return timestamp + random;
    }
}
