package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.groupbuying.entity.*;
import com.community.groupbuying.mapper.*;
import com.community.groupbuying.service.CommissionService;
import com.community.groupbuying.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRecordMapper paymentRecordMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final InventoryMapper inventoryMapper;
    private final LeaderInfoMapper leaderInfoMapper;
    private final CommissionMapper commissionMapper;

    @Override
    @Transactional
    public PaymentRecord pay(Long orderId, Integer payType) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常，只能支付待支付订单");
        }

        // 创建支付记录
        PaymentRecord record = new PaymentRecord();
        record.setOrderId(order.getId());
        record.setUserId(order.getUserId());
        record.setPayType(payType != null ? payType : 1);
        BigDecimal actualPay = order.getPayAmount() != null ? order.getPayAmount() : order.getTotalAmount();
        record.setAmount(actualPay);
        record.setTransactionId(UUID.randomUUID().toString().replace("-", ""));
        record.setPayStatus(1); // 支付成功
        record.setPayTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        paymentRecordMapper.insert(record);

        // 更新订单状态为已支付
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setPaymentId(record.getId());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        // 如果是团长订单，计算佣金
        if (order.getLeaderId() != null) {
            calculateCommissionForOrder(order);
        }

        return record;
    }

    @Override
    @Transactional
    public void refund(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态异常，只能退款已支付订单");
        }

        // 更新订单状态为退款中
        order.setStatus(7);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        // 释放库存（locked_stock）
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        for (OrderItem item : items) {
            Inventory inventory = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, item.getProductId())
            );
            if (inventory != null) {
                inventory.setLockedStock(inventory.getLockedStock() - item.getQuantity());
                inventory.setStock(inventory.getStock() + item.getQuantity());
                inventory.setUpdateTime(LocalDateTime.now());
                inventoryMapper.updateById(inventory);
            }
        }

        // 创建退款支付记录
        PaymentRecord refundRecord = new PaymentRecord();
        refundRecord.setOrderId(order.getId());
        refundRecord.setUserId(order.getUserId());
        refundRecord.setPayType(order.getPaymentId() != null ?
                paymentRecordMapper.selectById(order.getPaymentId()).getPayType() : 1);
        refundRecord.setAmount(order.getPayAmount());
        refundRecord.setTransactionId(UUID.randomUUID().toString().replace("-", ""));
        refundRecord.setPayStatus(3); // 已退款
        refundRecord.setPayTime(LocalDateTime.now());
        refundRecord.setCreateTime(LocalDateTime.now());
        refundRecord.setUpdateTime(LocalDateTime.now());
        paymentRecordMapper.insert(refundRecord);

        // 更新订单状态为已退款
        order.setStatus(8);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private void calculateCommissionForOrder(Order order) {
        if (order.getLeaderId() == null) {
            return;
        }
        LeaderInfo leader = leaderInfoMapper.selectById(order.getLeaderId());
        if (leader == null || leader.getCommissionRate() == null) {
            return;
        }

        BigDecimal baseAmount = order.getPayAmount() != null ? order.getPayAmount() : order.getTotalAmount();
        BigDecimal commissionAmount = baseAmount
                .multiply(leader.getCommissionRate())
                .setScale(2, RoundingMode.HALF_UP);

        Commission commission = new Commission();
        commission.setUserId(order.getLeaderId());
        commission.setOrderId(order.getId());
        commission.setAmount(commissionAmount);
        commission.setCommissionRate(leader.getCommissionRate());
        commission.setType(1); // 销售佣金
        commission.setStatus(0); // 待结算
        commission.setCreateTime(LocalDateTime.now());
        commission.setUpdateTime(LocalDateTime.now());
        commissionMapper.insert(commission);
    }
}
