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
@TableName(value = "oc_codex_entry", autoResultMap = true)
public class CodexEntry {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long worldId;

    private Long workspaceId;

    private Long userId;

    private String category;

    private String title;

    private String summary;

    private String coverUrl;

    private String content;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;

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
