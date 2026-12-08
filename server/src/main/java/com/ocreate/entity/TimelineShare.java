package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("oc_timeline_share")
public class TimelineShare {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long worldId;

    private Long workspaceId;

    private Long userId;

    private String slug;

    private String title;

    private String subtitle;

    private String themeColor;

    private Integer showDescriptions;

    private Integer showCharacters;

    private Integer showImages;

    private Integer showTags;

    private Integer showLocations;

    private Integer enabled;

    private Integer viewCount;

    @Version
    private Integer version = 0;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
