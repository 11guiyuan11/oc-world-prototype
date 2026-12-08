package com.ocreate.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CodexRequest {

    @NotBlank(message = "分类不能为空")
    @Size(max = 16, message = "分类过长")
    private String category;

    @NotBlank(message = "标题不能为空")
    @Size(max = 120, message = "标题最长 120 个字符")
    private String title;

    @Size(max = 255, message = "摘要最长 255 个字符")
    private String summary;

    @Size(max = 255, message = "封面地址过长")
    private String coverUrl;

    private String content;

    @Size(max = 20, message = "标签最多 20 个")
    private List<String> tags;

    private Boolean pinned;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
