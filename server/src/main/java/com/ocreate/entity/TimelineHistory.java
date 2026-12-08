package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName(value = "oc_timeline_history", autoResultMap = true)
public class TimelineHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long worldId;

    private Long eventId;

    @TableField(value = "snapshot_json", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> snapshot;

    private Integer version;

    private Long createdBy;

    private LocalDateTime createTime;
}
