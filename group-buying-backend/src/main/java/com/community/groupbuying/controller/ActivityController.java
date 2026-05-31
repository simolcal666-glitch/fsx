package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Activity;
import com.community.groupbuying.entity.ActivityProduct;
import com.community.groupbuying.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    // ---- 公开接口 ----

    @GetMapping("/list")
    public Result<IPage<Activity>> list(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(activityService.getActivityList(type, status, page, size));
    }

    @GetMapping("/{id}")
    public Result<Activity> detail(@PathVariable Long id) {
        return Result.success(activityService.getActivityDetail(id));
    }

    @GetMapping("/{id}/products")
    public Result<?> activityProducts(@PathVariable Long id) {
        return Result.success(activityService.getActivityProducts(id));
    }

    @GetMapping("/active")
    public Result<List<Activity>> activeActivities() {
        return Result.success(activityService.getActiveActivities());
    }

    // ---- 管理员接口 ----

    @PostMapping("/create")
    public Result<Activity> create(@RequestBody Activity activity) {
        return Result.success("创建成功", activityService.createActivity(activity));
    }

    @PutMapping("/{id}")
    public Result<Activity> update(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        return Result.success("更新成功", activityService.updateActivity(activity));
    }

    @PutMapping("/{id}/end")
    public Result<Void> end(@PathVariable Long id) {
        activityService.endActivity(id);
        return Result.success("活动已结束", null);
    }

    @PostMapping("/{id}/products")
    public Result<ActivityProduct> addProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long productId = ((Number) params.get("productId")).longValue();
        BigDecimal activityPrice = new BigDecimal(params.get("activityPrice").toString());
        Integer limitCount = params.get("limitCount") != null ? (Integer) params.get("limitCount") : 0;
        return Result.success("添加成功", activityService.addProductToActivity(id, productId, activityPrice, limitCount));
    }

    // ---- 保留原有接口（向后兼容，映射到 /api/admin/activities 和 /api/activities） ----
}
