package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal groupPrice;
    private Integer stock;
    private Integer sales;
    private String unit;
    private String mainImage;
    private String images; // JSON array of image URLs
    private String specification; // 规格
    private String origin; // 产地
    private Integer purchaseLimit; // 限购数量（0=不限）
    private Integer status; // 0: 下架, 1: 上架
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
