package com.ocreate.vo;

import com.ocreate.entity.MapMarker;
import lombok.Data;

@Data
public class MapMarkerVO {

    private Long id;
    private Long mapNodeId;
    private Integer version;
    private Double x;
    private Double y;
    private String name;
    private String color;
    private String icon;
    private String markerType;
    private Integer importance;
    private Boolean labelVisible;
    private String description;
    private Long codexId;
    private Long characterId;
    private Long eventId;
    private Long targetMapNodeId;

    public static MapMarkerVO from(MapMarker marker) {
        MapMarkerVO vo = new MapMarkerVO();
        vo.setId(marker.getId());
        vo.setMapNodeId(marker.getMapNodeId());
        vo.setVersion(marker.getVersion());
        vo.setX(marker.getX());
        vo.setY(marker.getY());
        vo.setName(marker.getName());
        vo.setColor(marker.getColor());
        vo.setIcon(marker.getIcon());
        vo.setMarkerType(marker.getMarkerType());
        vo.setImportance(marker.getImportance());
        vo.setLabelVisible(marker.getLabelVisible() == null || marker.getLabelVisible() == 1);
        vo.setDescription(marker.getDescription());
        vo.setCodexId(marker.getCodexId());
        vo.setCharacterId(marker.getCharacterId());
        vo.setEventId(marker.getEventId());
        vo.setTargetMapNodeId(marker.getTargetMapNodeId());
        return vo;
    }
}
