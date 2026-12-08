package com.ocreate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TimelineEventRequest {

    @NotNull(message = "纪年不能为空")
    @Min(value = 0, message = "纪年不能小于 0")
    private Integer calendarYear;

    @Size(max = 64, message = "显示日期最长 64 个字符")
    private String displayDate;

    @Size(max = 24, message = "事件类型过长")
    private String eventType;

    @Min(value = 0, message = "重要度不能小于 0")
    @Max(value = 2, message = "重要度不能大于 2")
    private Integer importance;

    private Long eraId;

    @Min(value = 0, message = "排序不能小于 0")
    private Integer sortOrder;

    @NotBlank(message = "事件标题不能为空")
    @Size(max = 120, message = "标题最长 120 个字符")
    private String title;

    private String description;

    private List<Long> characterIds;

    @Size(max = 12, message = "标签最多 12 个")
    private List<String> tags;

    @Size(max = 255, message = "图片地址过长")
    private String imageUrl;

    private Long locationMarkerId;

    private Long codexId;

    private List<Long> relatedEventIds;

    @Min(value = 0, message = "版本号不能小于 0")
    private Integer version;
}
