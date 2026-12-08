package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("oc_order")
public class PayOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private Long workspaceId;

    private String itemType;

    private String itemCode;

    private String itemName;

    private BigDecimal amount;

    private String currency;

    private String status;

    private String channel;

    private String channelTxnId;

    private String idempotencyKey;

    private String buyerId;

    private LocalDateTime expireTime;

    private LocalDateTime payTime;

    private LocalDateTime fulfillTime;

    @Version
    private Integer version = 0;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
