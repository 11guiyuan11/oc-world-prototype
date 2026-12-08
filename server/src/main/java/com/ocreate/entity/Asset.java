package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("oc_asset")
public class Asset {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long workspaceId;

    private String bizType;

    private String url;

    private String mime;

    private Long sizeBytes;

    private Integer width;

    private Integer height;

    private String sha256;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
