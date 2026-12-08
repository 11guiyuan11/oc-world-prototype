package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

@Data
public class ShareCardRequest {

    @NotNull(message = "角色不能为空")
    private Long characterId;

    private Map<String, Boolean> fields;

    @Size(max = 32, message = "主题过长")
    private String theme;

    @Pattern(regexp = "card|long|poster", message = "版式不合法")
    private String layout;

    @Pattern(regexp = "PUBLIC|UNLISTED", message = "可见性不合法")
    private String visibility;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
