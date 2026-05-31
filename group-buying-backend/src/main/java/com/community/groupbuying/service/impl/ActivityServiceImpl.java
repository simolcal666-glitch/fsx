package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.entity.Activity;
import com.community.groupbuying.entity.ActivityProduct;
import com.community.groupbuying.entity.Coupon;
import com.community.groupbuying.entity.Product;
import com.community.groupbuying.mapper.ActivityMapper;
import com.community.groupbuying.mapper.ActivityProductMapper;
import com.community.groupbuying.mapper.CouponMapper;
import com.community.groupbuying.mapper.ProductMapper;
import com.community.groupbuying.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;
    private final CouponMapper couponMapper;
    private final ActivityProductMapper activityProductMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public Activity createActivity(Activity activity) {
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        if (activity.getStatus() == null) {
            activity.setStatus(1); // 进行中
        }
        if (activity.getUsedCount() == null) {
            activity.setUsedCount(0);
        }
        activityMapper.insert(activity);
        return activity;
    }

    @Override
    public IPage<Activity> getActivityList(Integer type, Integer status, int page, int size) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Activity::getType, type);
        }
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        wrapper.orderByDesc(Activity::getCreateTime);
        return activityMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public Activity getActivityDetail(Long id) {
        return activityMapper.selectById(id);
    }

    @Override
    @Transactional
    public Activity updateActivity(Activity activity) {
        Activity existing = activityMapper.selectById(activity.getId());
        if (existing == null) {
            throw new RuntimeException("活动不存在");
        }
        activity.setUpdateTime(LocalDateTime.now());
        activityMapper.updateById(activity);
        return activityMapper.selectById(activity.getId());
    }

    @Override
    @Transactional
    public void endActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        activity.setStatus(2); // 已结束
        activity.setEndTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        activityMapper.updateById(activity);
    }

    @Override
    public List<Activity> getActiveActivities() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        // 进行中的活动(status=1)，或 status=0 但时间已到且未过期
        wrapper.and(w -> w
                .eq(Activity::getStatus, 1)
                .or(w2 -> w2.eq(Activity::getStatus, 0)
                        .le(Activity::getStartTime, now)
                        .ge(Activity::getEndTime, now))
        );
        wrapper.orderByDesc(Activity::getCreateTime);
        return activityMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public ActivityProduct addProductToActivity(Long activityId, Long productId, BigDecimal activityPrice, Integer limitCount) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        ActivityProduct ap = new ActivityProduct();
        ap.setActivityId(activityId);
        ap.setProductId(productId);
        ap.setActivityPrice(activityPrice);
        ap.setLimitCount(limitCount);
        ap.setSortOrder(0);
        activityProductMapper.insert(ap);
        return ap;
    }

    @Override
    public List<?> getActivityProducts(Long activityId) {
        // 查询活动关联的商品ID和活动价
        LambdaQueryWrapper<ActivityProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityProduct::getActivityId, activityId);
        wrapper.orderByAsc(ActivityProduct::getSortOrder);
        List<ActivityProduct> activityProducts = activityProductMapper.selectList(wrapper);

        if (activityProducts.isEmpty()) {
            return List.of();
        }

        // 获取商品ID列表
        List<Long> productIds = activityProducts.stream()
                .map(ActivityProduct::getProductId)
                .collect(Collectors.toList());

        // 查询商品详情
        List<Product> products = productMapper.selectBatchIds(productIds);

        // 构建商品ID到活动价的映射
        Map<Long, BigDecimal> priceMap = activityProducts.stream()
                .collect(Collectors.toMap(ActivityProduct::getProductId, ActivityProduct::getActivityPrice));

        // 合并商品信息和活动价
        return products.stream().map(product -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", product.getId());
            item.put("name", product.getName());
            item.put("description", product.getDescription());
            item.put("originalPrice", product.getOriginalPrice());
            item.put("activityPrice", priceMap.get(product.getId()));
            item.put("mainImage", product.getMainImage());
            item.put("stock", product.getStock());
            item.put("sales", product.getSales());
            item.put("unit", product.getUnit());
            return item;
        }).collect(Collectors.toList());
    }

    // ---- 向后兼容方法 ----

    @Override
    @Transactional
    public Activity add(Activity activity) {
        return createActivity(activity);
    }

    @Override
    @Transactional
    public Activity update(Long id, Activity activity) {
        activity.setId(id);
        return updateActivity(activity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        activityMapper.deleteById(id);
    }

    @Override
    public IPage<Activity> pageList(int page, int size) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Activity::getCreateTime);
        return activityMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public Coupon claimCoupon(Long userId, Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getStatus() != 1) {
            throw new RuntimeException("活动不存在或已结束");
        }

        if (activity.getEndTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("活动已过期");
        }

        // 检查是否已领取（通过 user_coupon 表检查）
        // 这里简化处理，复用 coupon 表
        Coupon coupon = new Coupon();
        coupon.setName(activity.getName() + " 优惠券");
        coupon.setType(1); // 满减券
        coupon.setMinAmount(activity.getMinAmount());
        coupon.setDiscountAmount(activity.getDiscountValue());
        coupon.setStartTime(activity.getStartTime());
        coupon.setEndTime(activity.getEndTime());
        coupon.setStatus(1);
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.insert(coupon);

        return coupon;
    }
}
