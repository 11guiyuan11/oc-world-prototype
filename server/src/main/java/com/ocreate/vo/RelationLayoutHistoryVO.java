package com.ocreate.vo;

import com.ocreate.dto.NodePosition;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class RelationLayoutHistoryVO {

    private Long id;
    private Long worldId;
    private String viewType;
    private String scope;
    private Long userId;
    private Map<Long, NodePosition> positions;
    private List<Long> pinnedIds;
    private Integer version;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createTime;
}
