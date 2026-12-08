package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("oc_order_item")
public class PayOrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String itemType;

    private String itemCode;

    private String itemName;

    private BigDecimal price;

    private Integer quantity;

    private Integer points;

    private String entitlementsJson;

    private String snapshotJson;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
