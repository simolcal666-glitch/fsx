package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inventory_log")
public class InventoryLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long orderId;
    private Integer changeType; // 1入库/2出库/3锁定/4释放
    private Integer quantity;
    private Integer beforeStock;
    private Integer afterStock;
    private String remark;
    private LocalDateTime createTime;
}
