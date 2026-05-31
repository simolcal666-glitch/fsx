package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("group_order")
public class GroupOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String groupNo;
    private Long activityId;
    private Long productId;
    private Long creatorId;
    private Long leaderId;
    private Integer targetCount;
    private Integer currentCount;
    private Integer status; // 0拼团中/1成功/2失败
    private LocalDateTime expireTime;
    private LocalDateTime successTime;
    private LocalDateTime failTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
