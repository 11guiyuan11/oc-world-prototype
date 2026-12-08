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
@TableName("oc_ai_usage")
public class AiUsage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String feature;

    private String model;

    private Integer promptTokens;

    private Integer completionTokens;

    private BigDecimal cost;

    private Integer creditCost;

    private Integer latencyMs;

    private String status;

    private String requestId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
