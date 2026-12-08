package com.ocreate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MapNodeCreateRequest {

    @NotBlank(message = "地图名称不能为空")
    @Size(max = 80, message = "地图名称最长 80 个字符")
    private String name;

    private Long parentId;

    private String level = "REGION";

    @Size(max = 500, message = "地图描述最长 500 个字符")
    private String description;
}
