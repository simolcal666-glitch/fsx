package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.groupbuying.entity.*;
import com.community.groupbuying.mapper.*;
import com.community.groupbuying.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final LeaderInfoMapper leaderInfoMapper;
    private final CommissionMapper commissionMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> data = new HashMap<>();

        // 用户数
        Long userCount = userMapper.selectCount(null);
        data.put("userCount", userCount);

        // 商品数
        Long productCount = productMapper.selectCount(null);
        data.put("productCount", productCount);

        // 订单数
        Long orderCount = orderMapper.selectCount(null);
        data.put("orderCount", orderCount);

        // 销售额（已完成的订单）
        List<Order> completedOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 5)
        );
        BigDecimal totalSales = completedOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalSales", totalSales);

        // 团长数
        Long leaderCount = leaderInfoMapper.selectCount(
                new LambdaQueryWrapper<LeaderInfo>().eq(LeaderInfo::getStatus, 1)
        );
        data.put("leaderCount", leaderCount);

        return data;
    }

    @Override
    public Map<String, Object> getSalesStats(String startDate, String endDate) {
        Map<String, Object> data = new HashMap<>();

        // 查询已完成的订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 5);
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Order::getCreatedAt, LocalDateTime.parse(startDate + "T00:00:00"));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Order::getCreatedAt, LocalDateTime.parse(endDate + "T23:59:59"));
        }

        List<Order> orders = orderMapper.selectList(wrapper);
        BigDecimal totalAmount = orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        data.put("orderCount", orders.size());
        data.put("totalAmount", totalAmount);

        return data;
    }

    @Override
    public List<Map<String, Object>> getTopProducts(Integer limit) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Product::getSales);
        wrapper.last("LIMIT " + (limit != null ? limit : 10));
        List<Product> products = productMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("name", p.getName());
            item.put("sales", p.getSales());
            item.put("groupPrice", p.getGroupPrice());
            item.put("mainImage", p.getMainImage());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getLeaderRanking(Integer limit) {
        // 查询审核通过的团长
        LambdaQueryWrapper<LeaderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaderInfo::getStatus, 1);
        wrapper.last("LIMIT " + (limit != null ? limit : 10));
        List<LeaderInfo> leaders = leaderInfoMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (LeaderInfo leader : leaders) {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", leader.getUserId());
            item.put("realName", leader.getRealName());
            item.put("communityName", leader.getCommunityName());
            item.put("commissionRate", leader.getCommissionRate());

            // 统计该团长的订单数
            Long orderCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>()
                            .eq(Order::getLeaderId, leader.getUserId())
                            .eq(Order::getStatus, 5)
            );
            item.put("completedOrderCount", orderCount);

            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getDailySalesTrend(int days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            List<Order> orders = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>()
                            .eq(Order::getStatus, 5)
                            .ge(Order::getCreatedAt, start)
                            .le(Order::getCreatedAt, end)
            );

            BigDecimal amount = orders.stream()
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("amount", amount);
            item.put("orderCount", orders.size());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getUserGrowthTrend(int days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            Long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .ge(User::getCreateTime, start)
                            .le(User::getCreateTime, end)
            );

            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", count);
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getCommunityOrderStats() {
        // 按团长维度统计订单量（每个团长代表一个社区）
        List<LeaderInfo> leaders = leaderInfoMapper.selectList(
                new LambdaQueryWrapper<LeaderInfo>().eq(LeaderInfo::getStatus, 1)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (LeaderInfo leader : leaders) {
            Long orderCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>()
                            .eq(Order::getLeaderId, leader.getUserId())
                            .ne(Order::getStatus, 6) // 排除已取消
            );
            BigDecimal totalAmount = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>()
                            .eq(Order::getLeaderId, leader.getUserId())
                            .eq(Order::getStatus, 5) // 已完成
                            .select(Order::getTotalAmount)
            ).stream().map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> item = new HashMap<>();
            item.put("leaderId", leader.getUserId());
            item.put("communityName", leader.getCommunityName());
            item.put("leaderName", leader.getRealName());
            item.put("orderCount", orderCount);
            item.put("totalAmount", totalAmount);
            result.add(item);
        }
        result.sort((a, b) -> Long.compare((long) b.get("orderCount"), (long) a.get("orderCount")));
        return result;
    }

    @Override
    public List<Map<String, Object>> getLeaderCommissionStats() {
        List<LeaderInfo> leaders = leaderInfoMapper.selectList(
                new LambdaQueryWrapper<LeaderInfo>().eq(LeaderInfo::getStatus, 1)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (LeaderInfo leader : leaders) {
            List<Commission> commissions = commissionMapper.selectList(
                    new LambdaQueryWrapper<Commission>()
                            .eq(Commission::getUserId, leader.getUserId())
            );
            BigDecimal totalCommission = commissions.stream()
                    .map(Commission::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal settled = commissions.stream()
                    .filter(c -> c.getStatus() == 1)
                    .map(Commission::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> item = new HashMap<>();
            item.put("leaderId", leader.getUserId());
            item.put("leaderName", leader.getRealName());
            item.put("communityName", leader.getCommunityName());
            item.put("commissionRate", leader.getCommissionRate());
            item.put("totalCommission", totalCommission);
            item.put("settledCommission", settled);
            item.put("pendingCommission", totalCommission.subtract(settled));
            result.add(item);
        }
        result.sort((a, b) -> ((BigDecimal) b.get("totalCommission")).compareTo((BigDecimal) a.get("totalCommission")));
        return result;
    }
}
