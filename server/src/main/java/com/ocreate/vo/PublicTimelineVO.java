package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class PublicTimelineVO {

    private String worldName;
    private String worldTagline;
    private String era;
    private String calendarName;
    private String title;
    private String subtitle;
    private String themeColor;
    private String slug;
    private Integer viewCount;
    private boolean watermark;
    private List<PublicTimelineEraVO> eras;
    private List<PublicTimelineEventVO> events;
}
