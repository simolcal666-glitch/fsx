package com.community.groupbuying.controller;

import com.community.groupbuying.dto.Result;
import com.community.groupbuying.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(statisticsService.getDashboardStats());
    }

    @GetMapping("/sales")
    public Result<Map<String, Object>> sales(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statisticsService.getSalesStats(startDate, endDate));
    }

    @GetMapping("/products/top")
    public Result<List<Map<String, Object>>> topProducts(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getTopProducts(limit));
    }

    @GetMapping("/leaders/ranking")
    public Result<List<Map<String, Object>>> leaderRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getLeaderRanking(limit));
    }

    @GetMapping("/sales/trend")
    public Result<List<Map<String, Object>>> salesTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        return Result.success(statisticsService.getDailySalesTrend(days));
    }

    @GetMapping("/users/growth")
    public Result<List<Map<String, Object>>> userGrowth(
            @RequestParam(defaultValue = "30") Integer days) {
        return Result.success(statisticsService.getUserGrowthTrend(days));
    }

    @GetMapping("/community")
    public Result<List<Map<String, Object>>> communityStats() {
        return Result.success(statisticsService.getCommunityOrderStats());
    }

    @GetMapping("/commission")
    public Result<List<Map<String, Object>>> commissionStats() {
        return Result.success(statisticsService.getLeaderCommissionStats());
    }
}
