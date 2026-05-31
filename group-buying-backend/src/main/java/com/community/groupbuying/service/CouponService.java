package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.entity.Coupon;
import com.community.groupbuying.entity.UserCoupon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CouponService {
    Coupon create(Coupon coupon);
    Coupon update(Long id, Coupon coupon);
    void delete(Long id);
    IPage<Coupon> list(Integer page, Integer size, Integer status);
    void claim(Long userId, Long couponId);
    List<Map<String, Object>> getMyCoupons(Long userId, Integer status);
    Map<String, Object> getAvailableCoupon(Long userId, Long orderAmount);
    void useCoupon(Long userCouponId, Long orderId);
    void refundCoupon(Long orderId);
    BigDecimal calculateDiscount(Long userId, Long userCouponId, BigDecimal orderAmount);
}
