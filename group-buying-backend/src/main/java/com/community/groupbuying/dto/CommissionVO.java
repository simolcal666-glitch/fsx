package com.community.groupbuying.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CommissionVO {
    private Long id;
    private Long userId;
    private Long orderId;
    private BigDecimal amount;
    private BigDecimal commissionRate;
    private Integer type; // 1销售佣金/2推广佣金
    private Integer status; // 0待结算/1已结算/2已提现
    private LocalDateTime settlementTime;
    private LocalDateTime createTime;
}
