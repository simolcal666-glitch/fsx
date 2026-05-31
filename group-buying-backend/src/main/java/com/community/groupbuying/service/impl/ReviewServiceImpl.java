package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.dto.ReviewRequest;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.entity.Review;
import com.community.groupbuying.mapper.OrderMapper;
import com.community.groupbuying.mapper.ReviewMapper;
import com.community.groupbuying.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public Review add(Long userId, ReviewRequest request) {
        Order order = orderMapper.selectById(request.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 5) {
            throw new RuntimeException("仅已完成的订单可评价");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setProductId(request.getProductId());
        review.setOrderId(request.getOrderId());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setStatus(1); // 默认通过
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.insert(review);

        return review;
    }

    @Override
    public IPage<Review> listByProduct(Long productId, int page, int size) {
        return getProductReviews(productId, page, size);
    }

    @Override
    @Transactional
    public Review createReview(Review review) {
        review.setStatus(1); // 默认通过
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.insert(review);
        return review;
    }

    @Override
    public IPage<Review> getProductReviews(Long productId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getProductId, productId);
        wrapper.eq(Review::getStatus, 1); // 只显示已通过的
        wrapper.orderByDesc(Review::getCreateTime);
        return reviewMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional
    public void replyReview(Long reviewId, String reply) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        review.setReply(reply);
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.updateById(review);
    }

    @Override
    public IPage<Order> getUnreviewedOrders(Long userId, int page, int size) {
        // 查询该用户已评价的订单ID
        List<Long> reviewedOrderIds = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .select(Review::getOrderId))
                .stream()
                .map(Review::getOrderId)
                .toList();

        // 查询已完成但未评价的订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        wrapper.eq(Order::getStatus, 5); // 已完成
        if (!reviewedOrderIds.isEmpty()) {
            wrapper.notIn(Order::getId, reviewedOrderIds);
        }
        wrapper.orderByDesc(Order::getCompleteTime);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
