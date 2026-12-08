package com.ocreate.vo;

import com.ocreate.entity.TimelineHistory;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TimelineHistoryVO {

    private Long id;
    private Long eventId;
    private Integer version;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createTime;

    public static TimelineHistoryVO from(TimelineHistory history) {
        TimelineHistoryVO vo = new TimelineHistoryVO();
        vo.setId(history.getId());
        vo.setEventId(history.getEventId());
        vo.setVersion(history.getVersion());
        vo.setCreatedBy(history.getCreatedBy());
        vo.setCreateTime(history.getCreateTime());
        return vo;
    }
}
