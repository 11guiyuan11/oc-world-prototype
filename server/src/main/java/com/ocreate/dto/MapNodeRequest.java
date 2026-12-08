package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class MapNodeRequest {

    @NotBlank(message = "地图名称不能为空")
    @Size(max = 80, message = "地图名称最长 80 个字符")
    private String name;

    @Size(max = 500, message = "地图描述最长 500 个字符")
    private String description;

    @Size(max = 255, message = "图片地址过长")
    private String imageUrl;

    private Integer imageWidth;

    private Integer imageHeight;

    private BigDecimal minZoom;

    private BigDecimal maxZoom;

    private Map<String, Object> settings;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
