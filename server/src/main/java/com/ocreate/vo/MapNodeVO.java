package com.ocreate.vo;

import com.ocreate.entity.MapNode;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class MapNodeVO {

    private Long id;
    private Long worldId;
    private Long parentId;
    private String name;
    private String description;
    private String level;
    private String imageUrl;
    private Integer imageWidth;
    private Integer imageHeight;
    private BigDecimal minZoom;
    private BigDecimal maxZoom;
    private Map<String, Object> settings;
    private Integer version;
    private Long updatedBy;
    private LocalDateTime updateTime;
    private List<MapMarkerVO> markers;
    private List<MapShapeVO> shapes;
    private List<MapRouteVO> routes;

    public static MapNodeVO from(MapNode node, List<MapMarkerVO> markers,
                                 List<MapShapeVO> shapes, List<MapRouteVO> routes) {
        MapNodeVO vo = new MapNodeVO();
        vo.setId(node.getId());
        vo.setWorldId(node.getWorldId());
        vo.setParentId(node.getParentId());
        vo.setName(node.getName());
        vo.setDescription(node.getDescription());
        vo.setLevel(node.getLevel());
        vo.setImageUrl(node.getImageUrl());
        vo.setImageWidth(node.getImageWidth());
        vo.setImageHeight(node.getImageHeight());
        vo.setMinZoom(node.getMinZoom());
        vo.setMaxZoom(node.getMaxZoom());
        vo.setSettings(node.getSettings());
        vo.setVersion(node.getVersion());
        vo.setUpdatedBy(node.getUpdatedBy());
        vo.setUpdateTime(node.getUpdateTime());
        vo.setMarkers(markers);
        vo.setShapes(shapes);
        vo.setRoutes(routes);
        return vo;
    }
}
