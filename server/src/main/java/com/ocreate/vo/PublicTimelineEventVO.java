package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class PublicTimelineEventVO {

    private Long id;
    private Integer calendarYear;
    private String displayDate;
    private String eventType;
    private Integer importance;
    private Long eraId;
    private String title;
    private String description;
    private String imageUrl;
    private List<String> tags;
    private List<PublicTimelineCharacterVO> characters;
    private String locationName;
}
