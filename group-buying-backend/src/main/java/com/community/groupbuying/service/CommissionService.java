package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.entity.Commission;
import com.community.groupbuying.entity.Order;

import java.math.BigDecimal;
import java.util.Map;

public interface CommissionService {
    void calculateCommission(Long orderId);
    void calculate(Order order);
    IPage<Commission> listByLeader(Long leaderId, int page, int size);
    BigDecimal getTotalByLeader(Long leaderId);
    void settle(Long commissionId);
    IPage<Commission> getUserCommissions(Long userId, Integer type, int page, int size);
    Map<String, BigDecimal> getCommissionSummary(Long userId);
    void withdraw(Long userId, Long commissionId);
}
