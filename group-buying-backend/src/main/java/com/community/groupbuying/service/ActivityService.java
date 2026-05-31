package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.entity.Activity;
import com.community.groupbuying.entity.ActivityProduct;
import com.community.groupbuying.entity.Coupon;

import java.math.BigDecimal;
import java.util.List;

public interface ActivityService {
    Activity createActivity(Activity activity);
    IPage<Activity> getActivityList(Integer type, Integer status, int page, int size);
    Activity getActivityDetail(Long id);
    Activity updateActivity(Activity activity);
    void endActivity(Long id);
    List<Activity> getActiveActivities();
    ActivityProduct addProductToActivity(Long activityId, Long productId, BigDecimal activityPrice, Integer limitCount);
    List<?> getActivityProducts(Long activityId);

    // 保留原有方法（向后兼容）
    Activity add(Activity activity);
    Activity update(Long id, Activity activity);
    void delete(Long id);
    IPage<Activity> pageList(int page, int size);
    Coupon claimCoupon(Long userId, Long activityId);
}
