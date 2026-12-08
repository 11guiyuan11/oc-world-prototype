package com.ocreate.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MapShapeRequest {

    @NotBlank(message = "图形类型不能为空")
    private String shapeType = "POLYGON";

    @Valid
    private List<MapPoint> points;

    @Size(max = 80, message = "标签最长 80 个字符")
    private String label;

    private Map<String, Object> style;

    private Integer version;
}
