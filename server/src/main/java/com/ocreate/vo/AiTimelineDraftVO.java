package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class AiTimelineDraftVO {

    private Integer calendarYear;
    private String displayDate;
    private String title;
    private String description;
    private String eventType;
    private Integer importance;
    private List<String> tags;
    private List<Long> characterIds;
    private Long eraId;
    private String reason;
}
