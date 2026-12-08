package com.ocreate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class AiCheckRequest {

    @NotNull(message = "世界观不能为空")
    private Long worldId;

    @NotBlank(message = "剧情片段不能为空")
    @Size(max = 6000, message = "剧情片段最长 6000 个字符")
    private String text;

    @Size(max = 6, message = "检查重点最多 6 项")
    private List<String> focusAreas;

    @Size(max = 20, message = "聚焦角色最多 20 个")
    private List<Long> characterIds;
}
