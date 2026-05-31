package com.community.groupbuying.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.entity.OrderItem;
import com.community.groupbuying.entity.Product;
import com.community.groupbuying.mapper.OrderItemMapper;
import com.community.groupbuying.mapper.OrderMapper;
import com.community.groupbuying.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduler {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;

    /**
     * 每5分钟扫描一次超时未支付订单（超过30分钟），自动取消并回补库存
     */
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void cancelExpiredOrders() {
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);
        List<Order> expiredOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 0)
                        .lt(Order::getCreatedAt, expireTime)
        );
        if (expiredOrders.isEmpty()) return;

        log.info("扫描到 {} 个超时未支付订单，开始自动取消", expiredOrders.size());
        for (Order order : expiredOrders) {
            try {
                order.setStatus(6); // 已取消
                order.setUpdatedAt(LocalDateTime.now());
                orderMapper.updateById(order);

                // 回补库存
                List<OrderItem> items = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
                );
                for (OrderItem item : items) {
                    Product product = productMapper.selectById(item.getProductId());
                    if (product != null) {
                        product.setStock(product.getStock() + item.getQuantity());
                        product.setSales(Math.max(0, product.getSales() - item.getQuantity()));
                        product.setUpdateTime(LocalDateTime.now());
                        productMapper.updateById(product);
                    }
                }
                log.info("已自动取消订单 {}", order.getOrderNo());
            } catch (Exception e) {
                log.error("自动取消订单 {} 失败", order.getOrderNo(), e);
            }
        }
    }
}
