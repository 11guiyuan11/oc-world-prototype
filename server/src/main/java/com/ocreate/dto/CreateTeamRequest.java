package com.ocreate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateTeamRequest {

    @NotBlank(message = "团队名称不能为空")
    @Size(max = 80, message = "团队名称最长 80 个字符")
    private String name;
}
