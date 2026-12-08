package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class WorldRequest {

    private Long workspaceId;

    @NotBlank(message = "世界观名称不能为空")
    @Size(max = 120, message = "名称最长 120 个字符")
    private String name;

    @Size(max = 255, message = "一句话简介最长 255 个字符")
    private String tagline;

    @Size(max = 10, message = "类型标签最多 10 个")
    private List<String> genreTags;

    @Size(max = 64, message = "时代背景最长 64 个字符")
    private String era;

    @Size(max = 64, message = "纪年名称最长 64 个字符")
    private String calendarName;

    private Integer calendarStart;

    @Size(max = 255, message = "封面地址过长")
    private String coverUrl;

    private String description;

    @Pattern(regexp = "PRIVATE|UNLISTED|PUBLIC", message = "可见性不合法")
    private String visibility;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
