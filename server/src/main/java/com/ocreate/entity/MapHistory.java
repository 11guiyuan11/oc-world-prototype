package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName(value = "oc_map_history", autoResultMap = true)
public class MapHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long mapNodeId;

    private Long worldId;

    @TableField(value = "snapshot_json", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> snapshot;

    private Integer version;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
