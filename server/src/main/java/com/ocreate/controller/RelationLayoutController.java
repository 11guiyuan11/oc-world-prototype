package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.RelationLayoutRequest;
import com.ocreate.service.RelationLayoutService;
import com.ocreate.vo.RelationLayoutHistoryVO;
import com.ocreate.vo.RelationLayoutVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "关系布局")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class RelationLayoutController {

    private final RelationLayoutService layoutService;

    @Operation(summary = "获取关系布局")
    @GetMapping("/worlds/{worldId}/relation-layout")
    public Result<RelationLayoutVO> get(@RequestAttribute("userId") Long userId,
                                        @PathVariable Long worldId,
                                        @RequestParam(defaultValue = "3D") String view,
                                        @RequestParam(defaultValue = "TEAM") String scope) {
        return Result.ok(layoutService.get(worldId, userId, view, scope));
    }

    @Operation(summary = "保存关系布局")
    @PutMapping("/worlds/{worldId}/relation-layout")
    public Result<RelationLayoutVO> save(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long worldId,
                                         @RequestParam(defaultValue = "3D") String view,
                                         @RequestParam(defaultValue = "TEAM") String scope,
                                         @Valid @RequestBody RelationLayoutRequest request) {
        return Result.ok(layoutService.save(worldId, userId, view, scope, request));
    }

    @Operation(summary = "重置关系布局")
    @DeleteMapping("/worlds/{worldId}/relation-layout")
    public Result<Void> reset(@RequestAttribute("userId") Long userId,
                              @PathVariable Long worldId,
                              @RequestParam(defaultValue = "3D") String view,
                              @RequestParam(defaultValue = "TEAM") String scope) {
        layoutService.reset(worldId, userId, view, scope);
        return Result.ok();
    }

    @Operation(summary = "关系布局历史")
    @GetMapping("/worlds/{worldId}/relation-layout/history")
    public Result<List<RelationLayoutHistoryVO>> history(@RequestAttribute("userId") Long userId,
                                                         @PathVariable Long worldId,
                                                         @RequestParam(defaultValue = "3D") String view,
                                                         @RequestParam(defaultValue = "TEAM") String scope) {
        return Result.ok(layoutService.history(worldId, userId, view, scope));
    }

    @Operation(summary = "恢复历史关系布局")
    @PostMapping("/worlds/{worldId}/relation-layout/history/{historyId}/restore")
    public Result<RelationLayoutVO> restore(@RequestAttribute("userId") Long userId,
                                            @PathVariable Long worldId,
                                            @PathVariable Long historyId,
                                            @RequestParam(defaultValue = "3D") String view,
                                            @RequestParam(defaultValue = "TEAM") String scope) {
        return Result.ok(layoutService.restore(worldId, userId, view, scope, historyId));
    }
}
