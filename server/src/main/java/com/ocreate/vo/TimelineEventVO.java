package com.ocreate.vo;

import com.ocreate.entity.TimelineEvent;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TimelineEventVO {

    private Long id;
    private Integer calendarYear;
    private String displayDate;
    private String eventType;
    private Integer importance;
    private Long eraId;
    private Integer sortOrder;
    private String title;
    private String description;
    private List<Long> characterIds;
    private List<String> tags;
    private String imageUrl;
    private Long locationMarkerId;
    private Long codexId;
    private List<Long> relatedEventIds;
    private Integer version;
    private LocalDateTime updateTime;

    public static TimelineEventVO from(TimelineEvent event) {
        TimelineEventVO vo = new TimelineEventVO();
        vo.setId(event.getId());
        vo.setCalendarYear(event.getCalendarYear());
        vo.setDisplayDate(event.getDisplayDate());
        vo.setEventType(event.getEventType());
        vo.setImportance(event.getImportance());
        vo.setEraId(event.getEraId());
        vo.setSortOrder(event.getSortOrder());
        vo.setTitle(event.getTitle());
        vo.setDescription(event.getDescription());
        vo.setCharacterIds(event.getCharacterIds());
        vo.setTags(event.getTags());
        vo.setImageUrl(event.getImageUrl());
        vo.setLocationMarkerId(event.getLocationMarkerId());
        vo.setCodexId(event.getCodexId());
        vo.setRelatedEventIds(event.getRelatedEventIds());
        vo.setVersion(event.getVersion());
        vo.setUpdateTime(event.getUpdateTime());
        return vo;
    }
}
