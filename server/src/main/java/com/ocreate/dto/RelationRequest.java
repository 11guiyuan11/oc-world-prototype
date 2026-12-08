package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RelationRequest {

    @NotNull(message = "起点角色不能为空")
    private Long sourceId;

    @NotNull(message = "终点角色不能为空")
    private Long targetId;

    @Size(max = 32, message = "关系类型最长 32 个字符")
    private String type;

    @Size(max = 80, message = "关系名最长 80 个字符")
    private String label;

    @Size(max = 16, message = "颜色值过长")
    private String color;

    @Pattern(regexp = "solid|dashed|dotted", message = "线型不合法")
    private String lineStyle;

    @Size(max = 255, message = "备注最长 255 个字符")
    private String note;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
