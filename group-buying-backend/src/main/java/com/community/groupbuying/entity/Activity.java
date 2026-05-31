package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("activity")
public class Activity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer type; // 1秒杀/2团购/3满减/4优惠券
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status; // 0未开始/1进行中/2已结束
    private Integer discountType; // 1满减/2折扣/3固定价格
    private BigDecimal discountValue;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;
    private Integer totalCount;
    private Integer usedCount;
    private Integer groupSize;
    private Integer groupTimeoutHours;
    private String bannerImage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
