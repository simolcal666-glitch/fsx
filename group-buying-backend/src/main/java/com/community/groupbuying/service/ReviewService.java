package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.ReviewRequest;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.entity.Review;

public interface ReviewService {
    Review add(Long userId, ReviewRequest request);
    IPage<Review> listByProduct(Long productId, int page, int size);
    Review createReview(Review review);
    IPage<Review> getProductReviews(Long productId, Integer pageNum, Integer pageSize);
    void replyReview(Long reviewId, String reply);
    IPage<Order> getUnreviewedOrders(Long userId, int page, int size);
}
