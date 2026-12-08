package com.ocreate.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MapHistoryVO {

    private Long id;
    private Long mapNodeId;
    private Integer version;
    private Long createdBy;
    private String createdByName;
    private Integer markerCount;
    private Integer shapeCount;
    private Integer routeCount;
    private LocalDateTime createTime;
}
