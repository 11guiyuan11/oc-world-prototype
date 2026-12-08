package com.ocreate.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("oc_workspace_invitation")
public class WorkspaceInvitation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long workspaceId;

    private String email;

    private String role;

    private String tokenHash;

    private Long invitedBy;

    private LocalDateTime expiresAt;

    private LocalDateTime acceptedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
