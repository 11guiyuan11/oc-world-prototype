package com.ocreate.vo;

import com.ocreate.entity.Relation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RelationVO {

    private Long id;
    private Long sourceId;
    private Long targetId;
    private String type;
    private String label;
    private String color;
    private String lineStyle;
    private String note;
    private Integer version;
    private LocalDateTime updateTime;

    public static RelationVO from(Relation relation) {
        RelationVO vo = new RelationVO();
        vo.setId(relation.getId());
        vo.setSourceId(relation.getSourceId());
        vo.setTargetId(relation.getTargetId());
        vo.setType(relation.getType());
        vo.setLabel(relation.getLabel());
        vo.setColor(relation.getColor());
        vo.setLineStyle(relation.getLineStyle());
        vo.setNote(relation.getNote());
        vo.setVersion(relation.getVersion());
        vo.setUpdateTime(relation.getUpdateTime());
        return vo;
    }
}
