package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("oc_map_marker")
public class MapMarker {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long mapNodeId;

    @Version
    private Integer version = 0;

    private Long worldId;

    private Long userId;

    private Double x;

    private Double y;

    private String name;

    private String color;

    private String icon;

    private String markerType;

    private Integer importance;

    private Integer labelVisible;

    private String description;

    private Long codexId;

    private Long characterId;

    private Long eventId;

    private Long targetMapNodeId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
