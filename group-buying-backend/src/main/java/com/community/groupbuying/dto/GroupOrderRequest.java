package com.community.groupbuying.dto;

import lombok.Data;

@Data
public class GroupOrderRequest {
    private Long activityId;
    private Long productId;
    private Integer quantity;
    private Long addressId;
    private Long leaderId;
    private String pickupPoint;
    private String remark;
}
