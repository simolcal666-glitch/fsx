package com.community.groupbuying.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private List<Long> cartIds;
    private Long addressId;
    private Long leaderId;
    private String pickupPoint;
    private String remark;
}
