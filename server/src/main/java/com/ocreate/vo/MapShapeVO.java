package com.ocreate.vo;

import com.ocreate.dto.MapPoint;
import com.ocreate.entity.MapShape;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MapShapeVO {

    private Long id;
    private Long mapNodeId;
    private String shapeType;
    private List<MapPoint> points;
    private String label;
    private Map<String, Object> style;
    private Integer version;

    public static MapShapeVO from(MapShape shape) {
        MapShapeVO vo = new MapShapeVO();
        vo.setId(shape.getId());
        vo.setMapNodeId(shape.getMapNodeId());
        vo.setShapeType(shape.getShapeType());
        vo.setPoints(shape.getPoints());
        vo.setLabel(shape.getLabel());
        vo.setStyle(shape.getStyle());
        vo.setVersion(shape.getVersion());
        return vo;
    }
}
