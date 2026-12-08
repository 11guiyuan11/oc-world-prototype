package com.ocreate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TimelineEraRequest {

    @NotBlank(message = "纪元名称不能为空")
    @Size(max = 64, message = "纪元名称最长 64 个字符")
    private String name;

    @NotNull(message = "起始年份不能为空")
    @Min(value = 0, message = "起始年份不能小于 0")
    private Integer startYear;

    @NotNull(message = "结束年份不能为空")
    @Min(value = 0, message = "结束年份不能小于 0")
    private Integer endYear;

    @Size(max = 16, message = "颜色值过长")
    private String color;

    @Size(max = 500, message = "纪元说明最长 500 个字符")
    private String description;

    @Min(value = 0, message = "排序不能小于 0")
    private Integer sortOrder;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
