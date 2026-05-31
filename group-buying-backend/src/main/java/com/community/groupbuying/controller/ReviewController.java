package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.dto.ReviewRequest;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.entity.Review;
import com.community.groupbuying.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/create")
    public Result<Review> create(@Valid @RequestBody ReviewRequest request, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("评价成功", reviewService.add(userId, request));
    }

    @GetMapping("/product/{productId}")
    public Result<IPage<Review>> productReviews(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.getProductReviews(productId, page, size));
    }

    @PostMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String reply = params.get("reply");
        reviewService.replyReview(id, reply);
        return Result.success("回复成功", null);
    }

    @GetMapping("/pending")
    public Result<IPage<Order>> pending(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(reviewService.getUnreviewedOrders(userId, page, size));
    }

    // 保留原有接口（向后兼容）
    @GetMapping("/product/{productId}/legacy")
    public Result<IPage<Review>> legacyListByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.listByProduct(productId, page, size));
    }
}
