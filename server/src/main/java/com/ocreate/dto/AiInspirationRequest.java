package com.ocreate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiInspirationRequest {

    @NotNull(message = "世界观不能为空")
    private Long worldId;

    @NotBlank(message = "追问内容不能为空")
    @Size(max = 2000, message = "追问内容最长 2000 个字符")
    private String prompt;

    private Long characterId;
}
