package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "oc_timeline_event", autoResultMap = true)
public class TimelineEvent {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long worldId;

    private Long workspaceId;

    private Long userId;

    private Integer calendarYear;

    private String displayDate;

    private String eventType;

    private Integer importance;

    private Long eraId;

    private Integer sortOrder;

    private String title;

    private String description;

    @TableField(value = "character_ids", typeHandler = JacksonTypeHandler.class)
    private List<Long> characterIds;

    @TableField(value = "tags", typeHandler = JacksonTypeHandler.class)
    private List<String> tags;

    private String imageUrl;

    private Long locationMarkerId;

    private Long codexId;

    @TableField(value = "related_event_ids", typeHandler = JacksonTypeHandler.class)
    private List<Long> relatedEventIds;

    @Version
    private Integer version = 0;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
