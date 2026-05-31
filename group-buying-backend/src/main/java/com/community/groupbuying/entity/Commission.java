package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("commission")
public class Commission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long orderId;
    private BigDecimal amount;
    private BigDecimal commissionRate;
    private Integer type; // 1销售佣金/2推广佣金
    private Integer status; // 0待结算/1已结算/2已提现
    private LocalDateTime settlementTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
