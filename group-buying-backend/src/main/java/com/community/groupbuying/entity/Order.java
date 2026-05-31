package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("order_info")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long leaderId;
    private Long groupOrderId;
    private Long couponId;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;   // 实付金额
    private Integer status;
    // 0: 待支付, 1: 已支付, 2: 已接单, 3: 已发货, 4: 待自提, 5: 已完成, 6: 已取消, 7: 退款中, 8: 已退款, 9: 换货中, 10: 换货完成
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String pickupPoint;
    private Long pickupPointId;     // 提货点ID
    private String remark;
    private String trackingNo;
    private String trackingCompany;
    private LocalDateTime payTime;
    private LocalDateTime completeTime; // 完成时间
    private Long paymentId;         // 支付记录ID
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private List<OrderItem> items;
}
