package com.community.groupbuying.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface StatisticsService {
    Map<String, Object> getDashboardStats();
    Map<String, Object> getSalesStats(String startDate, String endDate);
    List<Map<String, Object>> getTopProducts(Integer limit);
    List<Map<String, Object>> getLeaderRanking(Integer limit);
    List<Map<String, Object>> getDailySalesTrend(int days);
    List<Map<String, Object>> getUserGrowthTrend(int days);
    List<Map<String, Object>> getCommunityOrderStats();
    List<Map<String, Object>> getLeaderCommissionStats();
}
