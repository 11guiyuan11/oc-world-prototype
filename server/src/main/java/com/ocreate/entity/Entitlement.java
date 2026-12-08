package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("oc_entitlement")
public class Entitlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String planCode;

    private String sourceType;

    private Long sourceId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
