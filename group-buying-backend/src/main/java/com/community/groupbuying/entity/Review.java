package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private Long productId;
    private Integer rating; // 1-5
    private String content;
    private String images;
    private Integer isAnonymous;
    private Integer status; // 0待审核/1已通过/2已拒绝
    private String reply;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
