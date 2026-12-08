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
@TableName(value = "oc_character", autoResultMap = true)
public class Character {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long worldId;

    private Long workspaceId;

    private Long userId;

    private String name;

    @TableField(value = "aliases_json", typeHandler = JacksonTypeHandler.class)
    private List<String> aliases;

    private String identity;

    private String age;

    private String faction;

    private String avatarUrl;

    private String themeColor;

    private String intro;

    private String longBio;

    @TableField(value = "personality_tags", typeHandler = JacksonTypeHandler.class)
    private List<String> personalityTags;

    private String appearance;

    @TableField(value = "attributes_json", typeHandler = JacksonTypeHandler.class)
    private List<AttributeItem> attributes;

    @TableField(value = "taboos_json", typeHandler = JacksonTypeHandler.class)
    private List<String> taboos;

    private Integer pinned;

    @Version
    private Integer version = 0;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
