package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.ocreate.dto.NodePosition;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName(value = "oc_relation_layout", autoResultMap = true)
public class RelationLayout {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long worldId;

    private String viewType;

    private String scope;

    private Long userId;

    @TableField(value = "layout_json", typeHandler = JacksonTypeHandler.class)
    private Map<Long, NodePosition> positions;

    @TableField(value = "pinned_json", typeHandler = JacksonTypeHandler.class)
    private List<Long> pinnedIds;

    private Long updatedBy;

    @Version
    private Integer version = 0;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
