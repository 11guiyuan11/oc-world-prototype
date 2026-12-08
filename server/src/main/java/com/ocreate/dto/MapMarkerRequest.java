package com.ocreate.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MapMarkerRequest {

    @NotNull(message = "x 坐标不能为空")
    @DecimalMin(value = "0", message = "x 坐标不能小于 0")
    @DecimalMax(value = "1", message = "x 坐标不能大于 1")
    private Double x;

    @NotNull(message = "y 坐标不能为空")
    @DecimalMin(value = "0", message = "y 坐标不能小于 0")
    @DecimalMax(value = "1", message = "y 坐标不能大于 1")
    private Double y;

    @NotBlank(message = "标记名称不能为空")
    @Size(max = 80, message = "标记名称最长 80 个字符")
    private String name;

    @Size(max = 16, message = "颜色值过长")
    private String color;

    @Size(max = 32, message = "图标标识过长")
    private String icon;

    @Size(max = 32, message = "标记类型过长")
    private String markerType;

    private Integer importance;

    private Boolean labelVisible;

    @Size(max = 255, message = "描述最长 255 个字符")
    private String description;

    private Long codexId;

    private Long characterId;

    private Long eventId;

    private Long targetMapNodeId;

    private Integer version;
}
