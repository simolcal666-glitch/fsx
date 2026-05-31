package com.community.groupbuying.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.community.groupbuying.entity.Coupon;
import com.community.groupbuying.entity.UserCoupon;
import com.community.groupbuying.mapper.CouponMapper;
import com.community.groupbuying.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CouponScheduler {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    /**
     * 每10分钟扫描一次过期优惠券，禁用过期券并标记用户已过期券
     */
    @Scheduled(fixedRate = 600000)
    public void processExpiredCoupons() {
        try {
            LocalDateTime now = LocalDateTime.now();

            // 1. 禁用已过期的优惠券模板
            List<Coupon> expiredCoupons = couponMapper.selectList(
                    new LambdaQueryWrapper<Coupon>()
                            .eq(Coupon::getStatus, 1)
                            .isNotNull(Coupon::getEndTime)
                            .lt(Coupon::getEndTime, now)
            );
            if (!expiredCoupons.isEmpty()) {
                couponMapper.update(null,
                        new LambdaUpdateWrapper<Coupon>()
                                .eq(Coupon::getStatus, 1)
                                .isNotNull(Coupon::getEndTime)
                                .lt(Coupon::getEndTime, now)
                                .set(Coupon::getStatus, 0));
                log.info("已禁用 {} 个过期优惠券模板", expiredCoupons.size());
            }

            // 2. 标记用户已领取但过期且未使用的优惠券
            List<Coupon> allExpiredIds = couponMapper.selectList(
                    new LambdaQueryWrapper<Coupon>()
                            .isNotNull(Coupon::getEndTime)
                            .lt(Coupon::getEndTime, now)
                            .select(Coupon::getId)
            );
            if (!allExpiredIds.isEmpty()) {
                List<Long> couponIds = allExpiredIds.stream().map(Coupon::getId).toList();
                int updated = userCouponMapper.update(null,
                        new LambdaUpdateWrapper<UserCoupon>()
                                .in(UserCoupon::getCouponId, couponIds)
                                .eq(UserCoupon::getStatus, 0) // 未使用
                                .set(UserCoupon::getStatus, 2)); // 已过期
                if (updated > 0) {
                    log.info("已标记 {} 张用户优惠券为过期", updated);
                }
            }
        } catch (Exception e) {
            log.error("处理过期优惠券失败", e);
        }
    }
}
