package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.MapMarkerRequest;
import com.ocreate.dto.MapNodeCreateRequest;
import com.ocreate.dto.MapNodeRequest;
import com.ocreate.dto.MapPoint;
import com.ocreate.dto.MapRouteRequest;
import com.ocreate.dto.MapShapeRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.CodexEntry;
import com.ocreate.entity.MapHistory;
import com.ocreate.entity.MapMarker;
import com.ocreate.entity.MapNode;
import com.ocreate.entity.MapRoute;
import com.ocreate.entity.MapShape;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.TimelineEvent;
import com.ocreate.entity.World;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.CodexEntryMapper;
import com.ocreate.mapper.MapHistoryMapper;
import com.ocreate.mapper.MapMarkerMapper;
import com.ocreate.mapper.MapNodeMapper;
import com.ocreate.mapper.MapRouteMapper;
import com.ocreate.mapper.MapShapeMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.TimelineEventMapper;
import com.ocreate.vo.MapHistoryVO;
import com.ocreate.vo.MapMarkerVO;
import com.ocreate.vo.MapNodeVO;
import com.ocreate.vo.MapRouteVO;
import com.ocreate.vo.MapShapeVO;
import com.ocreate.websocket.MapSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MapService {

    private static final String LEVEL_WORLD = "WORLD";

    private final MapNodeMapper mapNodeMapper;
    private final MapMarkerMapper mapMarkerMapper;
    private final MapShapeMapper mapShapeMapper;
    private final MapRouteMapper mapRouteMapper;
    private final MapHistoryMapper mapHistoryMapper;
    private final CodexEntryMapper codexEntryMapper;
    private final CharacterMapper characterMapper;
    private final TimelineEventMapper timelineEventMapper;
    private final SysUserMapper sysUserMapper;
    private final WorldService worldService;
    private final MapSocketHandler mapSocketHandler;
    private final ObjectMapper objectMapper;

    @Transactional(rollbackFor = Exception.class)
    public MapNodeVO get(Long userId, Long worldId) {
        World world = worldService.requireWorld(worldId, userId, false);
        MapNode node = rootNode(worldId);
        if (node == null) {
            worldService.requireWorld(worldId, userId, true);
            node = new MapNode();
            node.setWorldId(worldId);
            node.setWorkspaceId(world.getWorkspaceId());
            node.setUserId(userId);
            node.setUpdatedBy(userId);
            node.setName(world.getName() + "·世界地图");
            node.setDescription("世界地图");
            node.setLevel(LEVEL_WORLD);
            node.setMinZoom(new BigDecimal("0.50"));
            node.setMaxZoom(new BigDecimal("4.00"));
            mapNodeMapper.insert(node);
        }
        return toVO(node);
    }

    public MapNodeVO getNode(Long userId, Long nodeId) {
        MapNode node = requireNode(nodeId, userId, false);
        return toVO(node);
    }

    public List<MapNodeVO> listNodes(Long userId, Long worldId) {
        worldService.requireWorld(worldId, userId, false);
        return mapNodeMapper.selectList(Wrappers.<MapNode>lambdaQuery()
                        .eq(MapNode::getWorldId, worldId)
                        .orderByAsc(MapNode::getLevel)
                        .orderByAsc(MapNode::getId))
                .stream()
                .map(this::summary)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MapNodeVO createChild(Long userId, Long worldId, MapNodeCreateRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        if (request.getParentId() == null) {
            throw new BusinessException(400, "MAP_4001", "缺少父地图");
        }
        MapNode parent = requireNode(request.getParentId(), userId, true);
        if (!worldId.equals(parent.getWorldId())) {
            throw new BusinessException(400, "MAP_4001", "父地图不属于该世界");
        }
        MapNode node = new MapNode();
        node.setWorldId(worldId);
        node.setWorkspaceId(world.getWorkspaceId());
        node.setUserId(userId);
        node.setUpdatedBy(userId);
        node.setParentId(parent.getId());
        node.setName(request.getName().trim());
        node.setDescription(request.getDescription());
        node.setLevel(StringUtils.hasText(request.getLevel()) ? request.getLevel().trim().toUpperCase() : "REGION");
        node.setMinZoom(new BigDecimal("0.50"));
        node.setMaxZoom(new BigDecimal("4.00"));
        mapNodeMapper.insert(node);
        return toVO(node);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapNodeVO updateNode(Long userId, Long nodeId, MapNodeRequest request) {
        MapNode node = requireNode(nodeId, userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        node.setVersion(request.getVersion());
        node.setName(request.getName().trim());
        node.setDescription(request.getDescription());
        node.setImageUrl(request.getImageUrl());
        node.setImageWidth(request.getImageWidth());
        node.setImageHeight(request.getImageHeight());
        if (request.getMinZoom() != null) {
            node.setMinZoom(request.getMinZoom());
        }
        if (request.getMaxZoom() != null) {
            node.setMaxZoom(request.getMaxZoom());
        }
        node.setSettings(request.getSettings());
        node.setUpdatedBy(userId);
        int rows = mapNodeMapper.updateById(node);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "地图已被其他请求修改，请刷新后重试");
        }
        MapNode saved = mapNodeMapper.selectById(nodeId);
        saveHistory(saved, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return toVO(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapMarkerVO addMarker(Long userId, Long nodeId, MapMarkerRequest request) {
        MapNode node = requireNode(nodeId, userId, true);
        validateMarker(node, request);
        MapMarker marker = new MapMarker();
        marker.setMapNodeId(nodeId);
        marker.setWorldId(node.getWorldId());
        marker.setUserId(userId);
        apply(marker, request);
        mapMarkerMapper.insert(marker);
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return MapMarkerVO.from(marker);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapMarkerVO updateMarker(Long userId, Long markerId, MapMarkerRequest request) {
        MapMarker marker = requireMarker(markerId, userId, true);
        if (request.getVersion() == null || !request.getVersion().equals(marker.getVersion())) {
            throw new BusinessException(409, "DATA_6001", "标记已被其他成员修改，请刷新后重试");
        }
        MapNode node = requireNode(marker.getMapNodeId(), userId, true);
        validateMarker(node, request);
        apply(marker, request);
        int rows = mapMarkerMapper.updateById(marker);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "标记已被其他成员修改，请刷新后重试");
        }
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return MapMarkerVO.from(mapMarkerMapper.selectById(markerId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteMarker(Long userId, Long markerId) {
        MapMarker marker = requireMarker(markerId, userId, true);
        MapNode node = requireNode(marker.getMapNodeId(), userId, true);
        mapMarkerMapper.deleteById(markerId);
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapShapeVO addShape(Long userId, Long nodeId, MapShapeRequest request) {
        MapNode node = requireNode(nodeId, userId, true);
        validateShapePoints(request.getPoints());
        MapShape shape = new MapShape();
        shape.setMapNodeId(nodeId);
        shape.setWorldId(node.getWorldId());
        shape.setUserId(userId);
        apply(shape, request);
        mapShapeMapper.insert(shape);
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return MapShapeVO.from(shape);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapShapeVO updateShape(Long userId, Long shapeId, MapShapeRequest request) {
        MapShape shape = requireShape(shapeId, userId, true);
        if (request.getVersion() == null || !request.getVersion().equals(shape.getVersion())) {
            throw new BusinessException(409, "DATA_6001", "区域已被其他成员修改，请刷新后重试");
        }
        MapNode node = requireNode(shape.getMapNodeId(), userId, true);
        validateShapePoints(request.getPoints());
        apply(shape, request);
        int rows = mapShapeMapper.updateById(shape);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "区域已被其他成员修改，请刷新后重试");
        }
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return MapShapeVO.from(mapShapeMapper.selectById(shapeId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteShape(Long userId, Long shapeId) {
        MapShape shape = requireShape(shapeId, userId, true);
        MapNode node = requireNode(shape.getMapNodeId(), userId, true);
        mapShapeMapper.deleteById(shapeId);
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapRouteVO addRoute(Long userId, Long nodeId, MapRouteRequest request) {
        MapNode node = requireNode(nodeId, userId, true);
        validatePoints(request.getPoints());
        validateRouteMarkers(nodeId, request);
        MapRoute route = new MapRoute();
        route.setMapNodeId(nodeId);
        route.setWorldId(node.getWorldId());
        route.setUserId(userId);
        apply(route, request);
        mapRouteMapper.insert(route);
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return MapRouteVO.from(route);
    }

    @Transactional(rollbackFor = Exception.class)
    public MapRouteVO updateRoute(Long userId, Long routeId, MapRouteRequest request) {
        MapRoute route = requireRoute(routeId, userId, true);
        if (request.getVersion() == null || !request.getVersion().equals(route.getVersion())) {
            throw new BusinessException(409, "DATA_6001", "路线已被其他成员修改，请刷新后重试");
        }
        MapNode node = requireNode(route.getMapNodeId(), userId, true);
        validatePoints(request.getPoints());
        validateRouteMarkers(route.getMapNodeId(), request);
        apply(route, request);
        int rows = mapRouteMapper.updateById(route);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "路线已被其他成员修改，请刷新后重试");
        }
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return MapRouteVO.from(mapRouteMapper.selectById(routeId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRoute(Long userId, Long routeId) {
        MapRoute route = requireRoute(routeId, userId, true);
        MapNode node = requireNode(route.getMapNodeId(), userId, true);
        mapRouteMapper.deleteById(routeId);
        saveHistory(node, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
    }

    public List<MapHistoryVO> history(Long userId, Long nodeId) {
        MapNode node = requireNode(nodeId, userId, false);
        List<MapHistory> rows = mapHistoryMapper.selectList(
                Wrappers.<MapHistory>lambdaQuery()
                        .eq(MapHistory::getMapNodeId, node.getId())
                        .orderByDesc(MapHistory::getId)
                        .last("LIMIT 40"));
        List<MapHistoryVO> result = new ArrayList<>();
        for (MapHistory row : rows) {
            MapHistoryVO vo = new MapHistoryVO();
            vo.setId(row.getId());
            vo.setMapNodeId(row.getMapNodeId());
            vo.setVersion(row.getVersion());
            vo.setCreatedBy(row.getCreatedBy());
            vo.setCreateTime(row.getCreateTime());
            SysUser user = sysUserMapper.selectById(row.getCreatedBy());
            vo.setCreatedByName(user == null ? "已注销用户" : user.getNickname());
            Map<String, Object> snapshot = row.getSnapshot();
            vo.setMarkerCount(sizeOf(snapshot, "markers"));
            vo.setShapeCount(sizeOf(snapshot, "shapes"));
            vo.setRouteCount(sizeOf(snapshot, "routes"));
            result.add(vo);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public MapNodeVO restore(Long userId, Long nodeId, Long historyId) {
        MapNode node = requireNode(nodeId, userId, true);
        MapHistory history = mapHistoryMapper.selectById(historyId);
        if (history == null || !nodeId.equals(history.getMapNodeId())) {
            throw new BusinessException(404, "MAP_4002", "地图历史不存在");
        }
        Map<String, Object> snapshot = history.getSnapshot();
        MapNodeVO snapshotNode = objectMapper.convertValue(snapshot.get("node"), MapNodeVO.class);
        if (snapshotNode == null) {
            throw new BusinessException(400, "MAP_4002", "地图快照损坏");
        }
        node.setName(snapshotNode.getName());
        node.setDescription(snapshotNode.getDescription());
        node.setImageUrl(snapshotNode.getImageUrl());
        node.setImageWidth(snapshotNode.getImageWidth());
        node.setImageHeight(snapshotNode.getImageHeight());
        node.setMinZoom(snapshotNode.getMinZoom());
        node.setMaxZoom(snapshotNode.getMaxZoom());
        node.setSettings(snapshotNode.getSettings());
        node.setUpdatedBy(userId);
        if (mapNodeMapper.updateById(node) == 0) {
            throw new BusinessException(409, "DATA_6001", "地图已被其他成员修改，请刷新后重试");
        }

        mapMarkerMapper.delete(Wrappers.<MapMarker>lambdaQuery().eq(MapMarker::getMapNodeId, nodeId));
        mapShapeMapper.delete(Wrappers.<MapShape>lambdaQuery().eq(MapShape::getMapNodeId, nodeId));
        mapRouteMapper.delete(Wrappers.<MapRoute>lambdaQuery().eq(MapRoute::getMapNodeId, nodeId));

        List<MapMarkerVO> markers = objectMapper.convertValue(
                snapshot.get("markers"), new TypeReference<List<MapMarkerVO>>() {});
        List<MapShapeVO> shapes = objectMapper.convertValue(
                snapshot.get("shapes"), new TypeReference<List<MapShapeVO>>() {});
        List<MapRouteVO> routes = objectMapper.convertValue(
                snapshot.get("routes"), new TypeReference<List<MapRouteVO>>() {});
        if (markers != null) {
            for (MapMarkerVO marker : markers) {
                MapMarker entity = new MapMarker();
                entity.setMapNodeId(nodeId);
                entity.setWorldId(node.getWorldId());
                entity.setUserId(userId);
                entity.setX(marker.getX());
                entity.setY(marker.getY());
                entity.setName(marker.getName());
                entity.setColor(marker.getColor());
                entity.setIcon(marker.getIcon());
                entity.setMarkerType(marker.getMarkerType());
                entity.setImportance(marker.getImportance());
                entity.setLabelVisible(Boolean.FALSE.equals(marker.getLabelVisible()) ? 0 : 1);
                entity.setDescription(marker.getDescription());
                entity.setCodexId(marker.getCodexId());
                entity.setCharacterId(marker.getCharacterId());
                entity.setEventId(marker.getEventId());
                entity.setTargetMapNodeId(marker.getTargetMapNodeId());
                mapMarkerMapper.insert(entity);
            }
        }
        if (shapes != null) {
            for (MapShapeVO shape : shapes) {
                MapShape entity = new MapShape();
                entity.setMapNodeId(nodeId);
                entity.setWorldId(node.getWorldId());
                entity.setUserId(userId);
                entity.setShapeType(shape.getShapeType());
                entity.setPoints(shape.getPoints());
                entity.setLabel(shape.getLabel());
                entity.setStyle(shape.getStyle());
                mapShapeMapper.insert(entity);
            }
        }
        if (routes != null) {
            for (MapRouteVO route : routes) {
                MapRoute entity = new MapRoute();
                entity.setMapNodeId(nodeId);
                entity.setWorldId(node.getWorldId());
                entity.setUserId(userId);
                entity.setSourceMarkerId(route.getSourceMarkerId());
                entity.setTargetMarkerId(route.getTargetMarkerId());
                entity.setPoints(route.getPoints());
                entity.setLabel(route.getLabel());
                entity.setStyle(route.getStyle());
                mapRouteMapper.insert(entity);
            }
        }
        MapNode saved = mapNodeMapper.selectById(nodeId);
        saveHistory(saved, userId);
        mapSocketHandler.broadcast(node.getWorldId(), node.getId(), userId);
        return toVO(saved);
    }

    private void saveHistory(MapNode node, Long userId) {
        MapHistory history = new MapHistory();
        history.setMapNodeId(node.getId());
        history.setWorldId(node.getWorldId());
        history.setVersion(node.getVersion());
        history.setCreatedBy(userId);
        history.setSnapshot(buildSnapshot(node));
        mapHistoryMapper.insert(history);
    }

    private Map<String, Object> buildSnapshot(MapNode node) {
        MapNodeVO vo = toVO(node);
        // JacksonTypeHandler 的默认 ObjectMapper 不注册 JavaTimeModule，
        // 快照中移除 LocalDateTime 字段，避免序列化失败。
        vo.setUpdateTime(null);
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("node", vo);
        snapshot.put("markers", vo.getMarkers());
        snapshot.put("shapes", vo.getShapes());
        snapshot.put("routes", vo.getRoutes());
        return snapshot;
    }

    private int sizeOf(Map<String, Object> snapshot, String key) {
        Object value = snapshot == null ? null : snapshot.get(key);
        return value instanceof List<?> list ? list.size() : 0;
    }

    private MapNode rootNode(Long worldId) {
        return mapNodeMapper.selectOne(Wrappers.<MapNode>lambdaQuery()
                .eq(MapNode::getWorldId, worldId)
                .eq(MapNode::getLevel, LEVEL_WORLD)
                .last("LIMIT 1"));
    }

    private MapNode requireNode(Long nodeId, Long userId, boolean write) {
        MapNode node = mapNodeMapper.selectById(nodeId);
        if (node == null) {
            throw new BusinessException(404, "DATA_6002", "地图不存在");
        }
        worldService.requireWorld(node.getWorldId(), userId, write);
        return node;
    }

    private MapMarker requireMarker(Long markerId, Long userId, boolean write) {
        MapMarker marker = mapMarkerMapper.selectById(markerId);
        if (marker == null) {
            throw new BusinessException(404, "DATA_6002", "地图标记不存在");
        }
        requireNode(marker.getMapNodeId(), userId, write);
        return marker;
    }

    private MapShape requireShape(Long shapeId, Long userId, boolean write) {
        MapShape shape = mapShapeMapper.selectById(shapeId);
        if (shape == null) {
            throw new BusinessException(404, "MAP_4003", "地图区域不存在");
        }
        requireNode(shape.getMapNodeId(), userId, write);
        return shape;
    }

    private MapRoute requireRoute(Long routeId, Long userId, boolean write) {
        MapRoute route = mapRouteMapper.selectById(routeId);
        if (route == null) {
            throw new BusinessException(404, "MAP_4004", "地图路线不存在");
        }
        requireNode(route.getMapNodeId(), userId, write);
        return route;
    }

    private MapNodeVO summary(MapNode node) {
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
        return vo;
    }

    private MapNodeVO toVO(MapNode node) {
        List<MapMarkerVO> markers = mapMarkerMapper.selectList(
                        Wrappers.<MapMarker>lambdaQuery()
                                .eq(MapMarker::getMapNodeId, node.getId())
                                .orderByAsc(MapMarker::getId))
                .stream()
                .map(MapMarkerVO::from)
                .toList();
        List<MapShapeVO> shapes = mapShapeMapper.selectList(
                        Wrappers.<MapShape>lambdaQuery()
                                .eq(MapShape::getMapNodeId, node.getId())
                                .orderByAsc(MapShape::getId))
                .stream()
                .map(MapShapeVO::from)
                .toList();
        List<MapRouteVO> routes = mapRouteMapper.selectList(
                        Wrappers.<MapRoute>lambdaQuery()
                                .eq(MapRoute::getMapNodeId, node.getId())
                                .orderByAsc(MapRoute::getId))
                .stream()
                .map(MapRouteVO::from)
                .toList();
        return MapNodeVO.from(node, markers, shapes, routes);
    }

    private void apply(MapMarker marker, MapMarkerRequest request) {
        marker.setX(request.getX());
        marker.setY(request.getY());
        marker.setName(request.getName().trim());
        marker.setColor(StringUtils.hasText(request.getColor()) ? request.getColor() : "#7c3aed");
        marker.setIcon(request.getIcon());
        marker.setMarkerType(StringUtils.hasText(request.getMarkerType()) ? request.getMarkerType() : "CITY");
        marker.setImportance(request.getImportance() == null ? 0 : request.getImportance());
        marker.setLabelVisible(Boolean.FALSE.equals(request.getLabelVisible()) ? 0 : 1);
        marker.setDescription(request.getDescription());
        marker.setCodexId(request.getCodexId());
        marker.setCharacterId(request.getCharacterId());
        marker.setEventId(request.getEventId());
        marker.setTargetMapNodeId(request.getTargetMapNodeId());
    }

    private void apply(MapShape shape, MapShapeRequest request) {
        shape.setShapeType(StringUtils.hasText(request.getShapeType()) ? request.getShapeType() : "POLYGON");
        shape.setPoints(request.getPoints());
        shape.setLabel(request.getLabel());
        shape.setStyle(request.getStyle());
    }

    private void apply(MapRoute route, MapRouteRequest request) {
        route.setSourceMarkerId(request.getSourceMarkerId());
        route.setTargetMarkerId(request.getTargetMarkerId());
        route.setPoints(request.getPoints());
        route.setLabel(request.getLabel());
        route.setStyle(request.getStyle());
    }

    private void validatePoints(List<MapPoint> points) {
        if (points == null || points.size() < 2) {
            throw new BusinessException(400, "MAP_4005", "至少需要两个坐标点");
        }
        for (MapPoint point : points) {
            if (point == null || point.getX() == null || point.getY() == null
                    || point.getX() < 0 || point.getX() > 1
                    || point.getY() < 0 || point.getY() > 1) {
                throw new BusinessException(400, "MAP_4005", "坐标点不合法");
            }
        }
    }

    private void validateShapePoints(List<MapPoint> points) {
        validatePoints(points);
        if (points.size() < 3) {
            throw new BusinessException(400, "MAP_4005", "区域至少需要三个顶点");
        }
    }

    private void validateRouteMarkers(Long nodeId, MapRouteRequest request) {
        for (Long markerId : new Long[]{request.getSourceMarkerId(), request.getTargetMarkerId()}) {
            if (markerId == null) {
                continue;
            }
            MapMarker marker = mapMarkerMapper.selectById(markerId);
            if (marker == null || !nodeId.equals(marker.getMapNodeId())) {
                throw new BusinessException(400, "MAP_4006", "路线关联的地点不属于当前地图");
            }
        }
    }

    private void validateMarker(MapNode node, MapMarkerRequest request) {
        if (request.getCodexId() != null) {
            long count = codexEntryMapper.selectCount(Wrappers.<CodexEntry>lambdaQuery()
                    .eq(CodexEntry::getId, request.getCodexId())
                    .eq(CodexEntry::getWorldId, node.getWorldId()));
            if (count == 0) {
                throw new BusinessException(400, "MAP_4006", "关联图鉴不存在");
            }
        }
        if (request.getCharacterId() != null) {
            long count = characterMapper.selectCount(Wrappers.<Character>lambdaQuery()
                    .eq(Character::getId, request.getCharacterId())
                    .eq(Character::getWorldId, node.getWorldId()));
            if (count == 0) {
                throw new BusinessException(400, "MAP_4006", "关联角色不存在");
            }
        }
        if (request.getEventId() != null) {
            long count = timelineEventMapper.selectCount(Wrappers.<TimelineEvent>lambdaQuery()
                    .eq(TimelineEvent::getId, request.getEventId())
                    .eq(TimelineEvent::getWorldId, node.getWorldId()));
            if (count == 0) {
                throw new BusinessException(400, "MAP_4006", "关联时间线事件不存在");
            }
        }
        if (request.getTargetMapNodeId() != null) {
            MapNode target = mapNodeMapper.selectById(request.getTargetMapNodeId());
            if (target == null || !node.getWorldId().equals(target.getWorldId())) {
                throw new BusinessException(400, "MAP_4006", "目标子地图不存在");
            }
        }
    }
}
