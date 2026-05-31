package com.community.groupbuying.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CartVO {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer stock;
    private Integer quantity;
    private Integer checked;
    private Boolean selected;
    private BigDecimal totalPrice;
    private LocalDateTime createTime;
}
