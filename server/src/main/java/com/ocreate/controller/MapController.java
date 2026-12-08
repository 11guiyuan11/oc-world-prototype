package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.MapMarkerRequest;
import com.ocreate.dto.MapNodeCreateRequest;
import com.ocreate.dto.MapNodeRequest;
import com.ocreate.dto.MapRouteRequest;
import com.ocreate.dto.MapShapeRequest;
import com.ocreate.service.MapService;
import com.ocreate.vo.MapHistoryVO;
import com.ocreate.vo.MapMarkerVO;
import com.ocreate.vo.MapNodeVO;
import com.ocreate.vo.MapRouteVO;
import com.ocreate.vo.MapShapeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "地图")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @Operation(summary = "获取世界根地图")
    @GetMapping("/worlds/{worldId}/map")
    public Result<MapNodeVO> get(@RequestAttribute("userId") Long userId,
                                 @PathVariable Long worldId) {
        return Result.ok(mapService.get(userId, worldId));
    }

    @Operation(summary = "获取地图列表")
    @GetMapping("/worlds/{worldId}/map-nodes")
    public Result<List<MapNodeVO>> listNodes(@RequestAttribute("userId") Long userId,
                                             @PathVariable Long worldId) {
        return Result.ok(mapService.listNodes(userId, worldId));
    }

    @Operation(summary = "获取单张地图")
    @GetMapping("/map-nodes/{id}")
    public Result<MapNodeVO> getNode(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long id) {
        return Result.ok(mapService.getNode(userId, id));
    }

    @Operation(summary = "创建子地图")
    @PostMapping("/worlds/{worldId}/map-nodes")
    public Result<MapNodeVO> createChild(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long worldId,
                                         @Valid @RequestBody MapNodeCreateRequest request) {
        return Result.ok(mapService.createChild(userId, worldId, request));
    }

    @Operation(summary = "更新地图信息")
    @PutMapping("/map-nodes/{id}")
    public Result<MapNodeVO> updateNode(@RequestAttribute("userId") Long userId,
                                        @PathVariable Long id,
                                        @Valid @RequestBody MapNodeRequest request) {
        return Result.ok(mapService.updateNode(userId, id, request));
    }

    @Operation(summary = "新增地图标记")
    @PostMapping("/map-nodes/{id}/markers")
    public Result<MapMarkerVO> addMarker(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long id,
                                         @Valid @RequestBody MapMarkerRequest request) {
        return Result.ok(mapService.addMarker(userId, id, request));
    }

    @Operation(summary = "更新地图标记")
    @PutMapping("/markers/{id}")
    public Result<MapMarkerVO> updateMarker(@RequestAttribute("userId") Long userId,
                                            @PathVariable Long id,
                                            @Valid @RequestBody MapMarkerRequest request) {
        return Result.ok(mapService.updateMarker(userId, id, request));
    }

    @Operation(summary = "删除地图标记")
    @DeleteMapping("/markers/{id}")
    public Result<Void> deleteMarker(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long id) {
        mapService.deleteMarker(userId, id);
        return Result.ok();
    }

    @Operation(summary = "新增地图区域")
    @PostMapping("/map-nodes/{id}/shapes")
    public Result<MapShapeVO> addShape(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody MapShapeRequest request) {
        return Result.ok(mapService.addShape(userId, id, request));
    }

    @Operation(summary = "更新地图区域")
    @PutMapping("/shapes/{id}")
    public Result<MapShapeVO> updateShape(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long id,
                                          @Valid @RequestBody MapShapeRequest request) {
        return Result.ok(mapService.updateShape(userId, id, request));
    }

    @Operation(summary = "删除地图区域")
    @DeleteMapping("/shapes/{id}")
    public Result<Void> deleteShape(@RequestAttribute("userId") Long userId,
                                    @PathVariable Long id) {
        mapService.deleteShape(userId, id);
        return Result.ok();
    }

    @Operation(summary = "新增地图路线")
    @PostMapping("/map-nodes/{id}/routes")
    public Result<MapRouteVO> addRoute(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody MapRouteRequest request) {
        return Result.ok(mapService.addRoute(userId, id, request));
    }

    @Operation(summary = "更新地图路线")
    @PutMapping("/routes/{id}")
    public Result<MapRouteVO> updateRoute(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long id,
                                          @Valid @RequestBody MapRouteRequest request) {
        return Result.ok(mapService.updateRoute(userId, id, request));
    }

    @Operation(summary = "删除地图路线")
    @DeleteMapping("/routes/{id}")
    public Result<Void> deleteRoute(@RequestAttribute("userId") Long userId,
                                    @PathVariable Long id) {
        mapService.deleteRoute(userId, id);
        return Result.ok();
    }

    @Operation(summary = "地图历史")
    @GetMapping("/map-nodes/{id}/history")
    public Result<List<MapHistoryVO>> history(@RequestAttribute("userId") Long userId,
                                              @PathVariable Long id) {
        return Result.ok(mapService.history(userId, id));
    }

    @Operation(summary = "恢复地图历史")
    @PostMapping("/map-nodes/{id}/history/{historyId}/restore")
    public Result<MapNodeVO> restore(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long id,
                                     @PathVariable Long historyId) {
        return Result.ok(mapService.restore(userId, id, historyId));
    }
}
