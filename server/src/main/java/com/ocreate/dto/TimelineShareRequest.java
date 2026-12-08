package com.ocreate.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TimelineShareRequest {

    @Size(max = 120, message = "分享标题最长 120 个字符")
    private String title;

    @Size(max = 255, message = "分享副标题最长 255 个字符")
    private String subtitle;

    @Size(max = 16, message = "颜色值过长")
    private String themeColor;

    private Boolean showDescriptions;

    private Boolean showCharacters;

    private Boolean showImages;

    private Boolean showTags;

    private Boolean showLocations;

    private Boolean enabled;

    private Integer version;
}
