package com.community.groupbuying.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "原价不能为空")
    private BigDecimal originalPrice;

    @NotNull(message = "团购价不能为空")
    private BigDecimal groupPrice;

    @NotNull(message = "库存不能为空")
    private Integer stock;

    private String unit;

    private String mainImage;

    private String images;

    private String specification;

    private String origin;

    private Integer purchaseLimit;

    private Integer status;
}
