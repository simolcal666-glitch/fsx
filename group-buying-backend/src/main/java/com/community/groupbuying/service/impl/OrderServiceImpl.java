package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.groupbuying.entity.*;
import com.community.groupbuying.mapper.*;
import com.community.groupbuying.service.CommissionService;
import com.community.groupbuying.service.CouponService;
import com.community.groupbuying.service.OrderService;
import com.community.groupbuying.entity.Activity;
import com.community.groupbuying.mapper.ActivityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final CommissionService commissionService;
    private final CouponService couponService;
    private final ActivityMapper activityMapper;

    @Override
    @Transactional
    public Order create(Long userId, List<Long> cartIds, Long addressId, Long leaderId, String pickupPoint, String remark, Long couponId) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }

        List<Cart> carts = cartMapper.selectBatchIds(cartIds);
        if (carts.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : carts) {
            if (!cart.getUserId().equals(userId)) {
                throw new RuntimeException("购物车项不属于当前用户");
            }
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new RuntimeException("商品 " + product.getName() + " 已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new RuntimeException("商品 " + product.getName() + " 库存不足");
            }
            // 限购校验
            if (product.getPurchaseLimit() != null && product.getPurchaseLimit() > 0) {
                // 查询该用户历史有效订单中该商品的总数量
                List<Order> userOrders = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .ne(Order::getStatus, 6) // 排除已取消
                        .ne(Order::getStatus, 8) // 排除已退款
                );
                int purchasedCount = 0;
                if (!userOrders.isEmpty()) {
                    List<Long> orderIds = userOrders.stream().map(Order::getId).toList();
                    List<OrderItem> existingItems = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>()
                            .in(OrderItem::getOrderId, orderIds)
                            .eq(OrderItem::getProductId, cart.getProductId())
                    );
                    purchasedCount = existingItems.stream().mapToInt(OrderItem::getQuantity).sum();
                }
                if (purchasedCount + cart.getQuantity() > product.getPurchaseLimit()) {
                    throw new RuntimeException("商品「" + product.getName() + "」限购" + product.getPurchaseLimit() + "件，您已购买" + purchasedCount + "件");
                }
            }
            totalAmount = totalAmount.add(product.getGroupPrice().multiply(new BigDecimal(cart.getQuantity())));
        }

        // 优惠券抵扣
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (couponId != null) {
            couponDiscount = couponService.calculateDiscount(userId, couponId, totalAmount);
        }
        // 满减活动抵扣
        BigDecimal activityDiscount = calculateActivityDiscount(totalAmount);
        // 取最优折扣（优惠券和满减不叠加，取较大值）
        BigDecimal discount = couponDiscount.max(activityDiscount);

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setLeaderId(leaderId);
        order.setCouponId(couponId);
        order.setDiscountAmount(discount);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount.subtract(discount).max(BigDecimal.ZERO));
        order.setStatus(0);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setPickupPoint(pickupPoint);
        order.setRemark(remark);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        // 使用优惠券
        if (couponId != null && couponDiscount.compareTo(BigDecimal.ZERO) > 0
                && couponDiscount.compareTo(activityDiscount) >= 0) {
            couponService.useCoupon(couponId, order.getId());
        }

        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPrice(product.getGroupPrice());
            item.setQuantity(cart.getQuantity());
            item.setTotalPrice(product.getGroupPrice().multiply(new BigDecimal(cart.getQuantity())));
            item.setCreateTime(LocalDateTime.now());
            orderItemMapper.insert(item);

            product.setStock(product.getStock() - cart.getQuantity());
            product.setSales(product.getSales() + cart.getQuantity());
            product.setUpdateTime(LocalDateTime.now());
            productMapper.updateById(product);
        }

        cartMapper.deleteBatchIds(cartIds);
        return order;
    }

    @Override
    @Transactional
    public Order createFromItems(Long userId, List<Map<String, Object>> items, Long addressId, Long leaderId,
                                  String pickupPoint, String remark, Long couponId) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("收货地址不存在");
        }
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("商品列表为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : items) {
            Long productId = ((Number) item.get("productId")).longValue();
            int quantity = item.get("quantity") != null ? ((Number) item.get("quantity")).intValue() : 1;

            Product product = productMapper.selectById(productId);
            if (product == null || product.getStatus() != 1) {
                throw new RuntimeException("商品已下架");
            }
            if (product.getStock() < quantity) {
                throw new RuntimeException("商品 " + product.getName() + " 库存不足");
            }
            totalAmount = totalAmount.add(product.getGroupPrice().multiply(new BigDecimal(quantity)));
        }

        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (couponId != null) {
            couponDiscount = couponService.calculateDiscount(userId, couponId, totalAmount);
        }
        BigDecimal activityDiscount = calculateActivityDiscount(totalAmount);
        BigDecimal discount = couponDiscount.max(activityDiscount);

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setLeaderId(leaderId);
        order.setCouponId(couponId);
        order.setDiscountAmount(discount);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount.subtract(discount).max(BigDecimal.ZERO));
        order.setStatus(0);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setPickupPoint(pickupPoint);
        order.setRemark(remark);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        if (couponId != null && couponDiscount.compareTo(BigDecimal.ZERO) > 0
                && couponDiscount.compareTo(activityDiscount) >= 0) {
            couponService.useCoupon(couponId, order.getId());
        }

        for (Map<String, Object> item : items) {
            Long productId = ((Number) item.get("productId")).longValue();
            int quantity = item.get("quantity") != null ? ((Number) item.get("quantity")).intValue() : 1;

            Product product = productMapper.selectById(productId);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setPrice(product.getGroupPrice());
            orderItem.setQuantity(quantity);
            orderItem.setTotalPrice(product.getGroupPrice().multiply(new BigDecimal(quantity)));
            orderItem.setCreateTime(LocalDateTime.now());
            orderItemMapper.insert(orderItem);

            product.setStock(product.getStock() - quantity);
            product.setSales(product.getSales() + quantity);
            product.setUpdateTime(LocalDateTime.now());
            productMapper.updateById(product);
        }

        return order;
    }

    @Override
    public Order getById(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    @Override
    public IPage<Order> pageByUserId(Long userId, int page, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<Order> pageByLeaderId(Long leaderId, int page, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getLeaderId, leaderId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public Order pay(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常");
        }
        order.setStatus(1);
        if (order.getPayAmount() == null || order.getPayAmount().compareTo(BigDecimal.ZERO) == 0) {
            order.setPayAmount(order.getTotalAmount());
        }
        order.setPayTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order accept(Long id, Long leaderId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getLeaderId().equals(leaderId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态异常，只能接单已支付的订单");
        }
        order.setStatus(2);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order ship(Long id, Long leaderId, String trackingNo, String trackingCompany) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getLeaderId().equals(leaderId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("订单状态异常，只能发货已接单的订单");
        }
        order.setStatus(3);
        if (trackingNo != null) order.setTrackingNo(trackingNo);
        if (trackingCompany != null) order.setTrackingCompany(trackingCompany);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order readyForPickup(Long id, Long leaderId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getLeaderId().equals(leaderId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new RuntimeException("订单状态异常");
        }
        order.setStatus(4);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order complete(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 3 && order.getStatus() != 4) {
            throw new RuntimeException("订单状态异常");
        }
        order.setStatus(5);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        // 触发佣金计算
        commissionService.calculate(order);

        return order;
    }

    @Override
    @Transactional
    public Order cancel(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常，只能取消待支付订单");
        }
        order.setStatus(6);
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
                product.setSales(product.getSales() - item.getQuantity());
                product.setUpdateTime(LocalDateTime.now());
                productMapper.updateById(product);
            }
        }

        return order;
    }

    @Override
    @Transactional
    public Order refund(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2 && order.getStatus() != 3 && order.getStatus() != 4) {
            throw new RuntimeException("当前订单状态无法申请退款");
        }
        order.setStatus(7);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order confirmRefund(Long id, Long adminId) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 7) {
            throw new RuntimeException("订单状态异常，只能确认退款中的订单");
        }
        order.setStatus(8);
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
                product.setSales(product.getSales() - item.getQuantity());
                product.setUpdateTime(LocalDateTime.now());
                productMapper.updateById(product);
            }
        }

        return order;
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return timestamp + random;
    }

    /**
     * 计算满减活动折扣（取最优活动）
     */
    private BigDecimal calculateActivityDiscount(BigDecimal totalAmount) {
        LocalDateTime now = LocalDateTime.now();
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getType, 3) // 满减类型
                        .eq(Activity::getStatus, 1) // 进行中
                        .le(Activity::getStartTime, now)
                        .ge(Activity::getEndTime, now)
        );
        BigDecimal bestDiscount = BigDecimal.ZERO;
        for (Activity act : activities) {
            if (act.getMinAmount() != null && totalAmount.compareTo(act.getMinAmount()) >= 0
                    && act.getDiscountValue() != null) {
                BigDecimal d = act.getDiscountValue();
                if (act.getMaxDiscount() != null && d.compareTo(act.getMaxDiscount()) > 0) {
                    d = act.getMaxDiscount();
                }
                if (d.compareTo(bestDiscount) > 0) {
                    bestDiscount = d;
                }
            }
        }
        return bestDiscount;
    }

    @Override
    @Transactional
    public Order applyExchange(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 3 && order.getStatus() != 4 && order.getStatus() != 5) {
            throw new RuntimeException("当前订单状态无法申请换货");
        }
        order.setStatus(9);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order confirmExchange(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        // 团长或管理员可确认换货
        if (order.getLeaderId() != null && !order.getLeaderId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 9) {
            throw new RuntimeException("订单状态异常，只能确认换货中的订单");
        }
        order.setStatus(10);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order rejectExchange(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getLeaderId() != null && !order.getLeaderId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 9) {
            throw new RuntimeException("订单状态异常");
        }
        // 拒绝换货，恢复为已完成状态
        order.setStatus(5);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order adminAccept(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1) throw new RuntimeException("订单状态异常，只能接单已支付的订单");
        order.setStatus(2);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order adminShip(Long id, String trackingNo, String trackingCompany) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 2) throw new RuntimeException("订单状态异常，只能发货已接单的订单");
        order.setStatus(3);
        if (trackingNo != null) order.setTrackingNo(trackingNo);
        if (trackingCompany != null) order.setTrackingCompany(trackingCompany);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    @Override
    @Transactional
    public Order adminComplete(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 3 && order.getStatus() != 4) throw new RuntimeException("订单状态异常");
        order.setStatus(5);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        commissionService.calculate(order);
        return order;
    }

    @Override
    @Transactional
    public Order adminConfirmRefund(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 7) throw new RuntimeException("只能确认退款中的订单");
        order.setStatus(8);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        // 回补库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSales(product.getSales() - item.getQuantity());
                product.setUpdateTime(LocalDateTime.now());
                productMapper.updateById(product);
            }
        }
        return order;
    }
}
