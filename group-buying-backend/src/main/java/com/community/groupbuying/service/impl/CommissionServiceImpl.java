package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.entity.Commission;
import com.community.groupbuying.entity.LeaderInfo;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.mapper.CommissionMapper;
import com.community.groupbuying.mapper.LeaderInfoMapper;
import com.community.groupbuying.mapper.OrderMapper;
import com.community.groupbuying.service.CommissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CommissionServiceImpl implements CommissionService {

    private final CommissionMapper commissionMapper;
    private final LeaderInfoMapper leaderInfoMapper;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public void calculateCommission(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order != null) {
            calculate(order);
        }
    }

    @Override
    @Transactional
    public void calculate(Order order) {
        if (order.getLeaderId() == null) {
            return;
        }

        LeaderInfo leader = leaderInfoMapper.selectById(order.getLeaderId());
        if (leader == null || leader.getCommissionRate() == null) {
            return;
        }

        BigDecimal commissionAmount = order.getTotalAmount()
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

    @Override
    public IPage<Commission> listByLeader(Long leaderId, int page, int size) {
        LambdaQueryWrapper<Commission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Commission::getUserId, leaderId);
        wrapper.orderByDesc(Commission::getCreateTime);
        return commissionMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public BigDecimal getTotalByLeader(Long leaderId) {
        LambdaQueryWrapper<Commission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Commission::getUserId, leaderId);
        wrapper.eq(Commission::getStatus, 1); // 已结算
        List<Commission> list = commissionMapper.selectList(wrapper);
        return list.stream()
                .map(Commission::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    @Transactional
    public void settle(Long commissionId) {
        Commission commission = commissionMapper.selectById(commissionId);
        if (commission == null) {
            throw new RuntimeException("佣金记录不存在");
        }
        if (commission.getStatus() != 0) {
            throw new RuntimeException("佣金已结算或状态异常");
        }
        commission.setStatus(1); // 已结算
        commission.setSettlementTime(LocalDateTime.now());
        commission.setUpdateTime(LocalDateTime.now());
        commissionMapper.updateById(commission);
    }

    @Override
    public IPage<Commission> getUserCommissions(Long userId, Integer type, int page, int size) {
        LambdaQueryWrapper<Commission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Commission::getUserId, userId);
        if (type != null) {
            wrapper.eq(Commission::getType, type);
        }
        wrapper.orderByDesc(Commission::getCreateTime);
        return commissionMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Map<String, BigDecimal> getCommissionSummary(Long userId) {
        Map<String, BigDecimal> summary = new HashMap<>();

        // 总收入（已结算）
        LambdaQueryWrapper<Commission> settledWrapper = new LambdaQueryWrapper<>();
        settledWrapper.eq(Commission::getUserId, userId);
        settledWrapper.eq(Commission::getStatus, 1);
        List<Commission> settledList = commissionMapper.selectList(settledWrapper);
        BigDecimal totalIncome = settledList.stream()
                .map(Commission::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 待结算
        LambdaQueryWrapper<Commission> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Commission::getUserId, userId);
        pendingWrapper.eq(Commission::getStatus, 0);
        List<Commission> pendingList = commissionMapper.selectList(pendingWrapper);
        BigDecimal pendingAmount = pendingList.stream()
                .map(Commission::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 已提现
        LambdaQueryWrapper<Commission> withdrawnWrapper = new LambdaQueryWrapper<>();
        withdrawnWrapper.eq(Commission::getUserId, userId);
        withdrawnWrapper.eq(Commission::getStatus, 2);
        List<Commission> withdrawnList = commissionMapper.selectList(withdrawnWrapper);
        BigDecimal withdrawnAmount = withdrawnList.stream()
                .map(Commission::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        summary.put("totalIncome", totalIncome);
        summary.put("pendingAmount", pendingAmount);
        summary.put("withdrawnAmount", withdrawnAmount);
        return summary;
    }

    @Override
    @Transactional
    public void withdraw(Long userId, Long commissionId) {
        Commission commission = commissionMapper.selectById(commissionId);
        if (commission == null || !commission.getUserId().equals(userId)) {
            throw new RuntimeException("佣金记录不存在");
        }
        if (commission.getStatus() != 1) {
            throw new RuntimeException("佣金状态异常，只能提现已结算的佣金");
        }
        commission.setStatus(2); // 已提现
        commission.setUpdateTime(LocalDateTime.now());
        commissionMapper.updateById(commission);
    }
}
