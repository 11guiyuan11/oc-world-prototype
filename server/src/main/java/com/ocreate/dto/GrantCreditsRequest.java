package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GrantCreditsRequest {

    @NotNull(message = "点数不能为空")
    @Min(value = 1, message = "点数必须大于 0")
    private Integer points;

    @Size(max = 255, message = "备注最长 255 个字符")
    private String remark;
}
