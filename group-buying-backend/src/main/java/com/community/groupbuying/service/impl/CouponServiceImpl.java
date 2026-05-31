package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.entity.Coupon;
import com.community.groupbuying.entity.UserCoupon;
import com.community.groupbuying.mapper.CouponMapper;
import com.community.groupbuying.mapper.UserCouponMapper;
import com.community.groupbuying.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    @Transactional
    public Coupon create(Coupon coupon) {
        coupon.setUsedCount(0);
        coupon.setStatus(1);
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.insert(coupon);
        return coupon;
    }

    @Override
    @Transactional
    public Coupon update(Long id, Coupon coupon) {
        Coupon existing = couponMapper.selectById(id);
        if (existing == null) throw new RuntimeException("优惠券不存在");
        coupon.setId(id);
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.updateById(coupon);
        return couponMapper.selectById(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        couponMapper.deleteById(id);
    }

    @Override
    public IPage<Coupon> list(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Coupon::getStatus, status);
        wrapper.orderByDesc(Coupon::getCreateTime);
        return couponMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public void claim(Long userId, Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new RuntimeException("优惠券不存在或已下架");
        }
        if (coupon.getTotalCount() != null && coupon.getUsedCount() >= coupon.getTotalCount()) {
            throw new RuntimeException("优惠券已领完");
        }
        if (coupon.getEndTime() != null && coupon.getEndTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("优惠券已过期");
        }

        // 检查是否已领取
        Long count = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId)
        );
        if (count > 0) throw new RuntimeException("已领取过该优惠券");

        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus(0);
        uc.setCreateTime(LocalDateTime.now());
        userCouponMapper.insert(uc);

        // 更新已领取数
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.updateById(coupon);
    }

    @Override
    public List<Map<String, Object>> getMyCoupons(Long userId, Integer status) {
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        if (status != null) wrapper.eq(UserCoupon::getStatus, status);
        wrapper.orderByDesc(UserCoupon::getCreateTime);
        List<UserCoupon> userCoupons = userCouponMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("id", uc.getId());
            item.put("couponId", coupon.getId());
            item.put("name", coupon.getName());
            item.put("type", coupon.getType());
            item.put("minAmount", coupon.getMinAmount());
            item.put("discountAmount", coupon.getDiscountAmount());
            item.put("discountRate", coupon.getDiscountRate());
            item.put("status", uc.getStatus());
            item.put("endTime", coupon.getEndTime());
            item.put("useTime", uc.getUseTime());
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> getAvailableCoupon(Long userId, Long orderAmount) {
        // 找到用户可用的最优优惠券
        List<Map<String, Object>> coupons = getMyCoupons(userId, 0);
        Map<String, Object> best = null;
        BigDecimal bestDiscount = BigDecimal.ZERO;

        for (Map<String, Object> c : coupons) {
            BigDecimal minAmount = (BigDecimal) c.get("minAmount");
            if (minAmount != null && BigDecimal.valueOf(orderAmount).compareTo(minAmount) < 0) continue;

            Integer type = (Integer) c.get("type");
            BigDecimal discount;
            if (type == 1) {
                discount = (BigDecimal) c.get("discountAmount");
            } else {
                BigDecimal rate = (BigDecimal) c.get("discountRate");
                discount = BigDecimal.valueOf(orderAmount).multiply(BigDecimal.ONE.subtract(rate));
            }

            if (discount != null && discount.compareTo(bestDiscount) > 0) {
                bestDiscount = discount;
                best = c;
            }
        }
        return best;
    }

    @Override
    @Transactional
    public void useCoupon(Long userCouponId, Long orderId) {
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null || uc.getStatus() != 0) return;
        uc.setStatus(1);
        uc.setOrderId(orderId);
        uc.setUseTime(LocalDateTime.now());
        userCouponMapper.updateById(uc);
    }

    @Override
    @Transactional
    public void refundCoupon(Long orderId) {
        UserCoupon uc = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getOrderId, orderId)
        );
        if (uc != null && uc.getStatus() == 1) {
            uc.setStatus(0);
            uc.setOrderId(null);
            uc.setUseTime(null);
            userCouponMapper.updateById(uc);
        }
    }

    @Override
    public BigDecimal calculateDiscount(Long userId, Long userCouponId, BigDecimal orderAmount) {
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null || !uc.getUserId().equals(userId) || uc.getStatus() != 0) {
            return BigDecimal.ZERO;
        }
        Coupon coupon = couponMapper.selectById(uc.getCouponId());
        if (coupon == null || coupon.getStatus() != 1) {
            return BigDecimal.ZERO;
        }
        if (coupon.getEndTime() != null && coupon.getEndTime().isBefore(LocalDateTime.now())) {
            return BigDecimal.ZERO;
        }
        if (coupon.getMinAmount() != null && orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return BigDecimal.ZERO;
        }
        if (coupon.getType() == 1 && coupon.getDiscountAmount() != null) {
            return coupon.getDiscountAmount();
        }
        if (coupon.getType() == 2 && coupon.getDiscountRate() != null) {
            return orderAmount.multiply(BigDecimal.ONE.subtract(coupon.getDiscountRate()));
        }
        return BigDecimal.ZERO;
    }
}
