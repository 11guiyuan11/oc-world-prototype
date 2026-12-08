package com.ocreate.vo;

import com.ocreate.entity.TimelineEra;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TimelineEraVO {

    private Long id;
    private String name;
    private Integer startYear;
    private Integer endYear;
    private String color;
    private String description;
    private Integer sortOrder;
    private Integer version;
    private LocalDateTime updateTime;

    public static TimelineEraVO from(TimelineEra era) {
        TimelineEraVO vo = new TimelineEraVO();
        vo.setId(era.getId());
        vo.setName(era.getName());
        vo.setStartYear(era.getStartYear());
        vo.setEndYear(era.getEndYear());
        vo.setColor(era.getColor());
        vo.setDescription(era.getDescription());
        vo.setSortOrder(era.getSortOrder());
        vo.setVersion(era.getVersion());
        vo.setUpdateTime(era.getUpdateTime());
        return vo;
    }
}
