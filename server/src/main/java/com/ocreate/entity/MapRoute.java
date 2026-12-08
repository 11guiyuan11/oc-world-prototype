package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.ocreate.dto.MapPoint;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName(value = "oc_map_route", autoResultMap = true)
public class MapRoute {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long mapNodeId;

    private Long worldId;

    private Long userId;

    private Long sourceMarkerId;

    private Long targetMarkerId;

    @TableField(value = "points_json", typeHandler = JacksonTypeHandler.class)
    private List<MapPoint> points;

    private String label;

    @TableField(value = "style_json", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> style;

    @Version
    private Integer version = 0;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
