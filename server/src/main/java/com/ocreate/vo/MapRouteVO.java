package com.ocreate.vo;

import com.ocreate.dto.MapPoint;
import com.ocreate.entity.MapRoute;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MapRouteVO {

    private Long id;
    private Long mapNodeId;
    private Long sourceMarkerId;
    private Long targetMarkerId;
    private List<MapPoint> points;
    private String label;
    private Map<String, Object> style;
    private Integer version;

    public static MapRouteVO from(MapRoute route) {
        MapRouteVO vo = new MapRouteVO();
        vo.setId(route.getId());
        vo.setMapNodeId(route.getMapNodeId());
        vo.setSourceMarkerId(route.getSourceMarkerId());
        vo.setTargetMarkerId(route.getTargetMarkerId());
        vo.setPoints(route.getPoints());
        vo.setLabel(route.getLabel());
        vo.setStyle(route.getStyle());
        vo.setVersion(route.getVersion());
        return vo;
    }
}
