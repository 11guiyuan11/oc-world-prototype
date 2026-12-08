package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.RelationRequest;
import com.ocreate.service.RelationService;
import com.ocreate.vo.RelationVO;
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

@Tag(name = "人物关系")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class RelationController {

    private final RelationService relationService;

    @Operation(summary = "关系列表")
    @GetMapping("/worlds/{worldId}/relations")
    public Result<List<RelationVO>> list(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long worldId) {
        return Result.ok(relationService.list(userId, worldId));
    }

    @Operation(summary = "创建关系")
    @PostMapping("/worlds/{worldId}/relations")
    public Result<RelationVO> create(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long worldId,
                                     @Valid @RequestBody RelationRequest request) {
        return Result.ok(relationService.create(userId, worldId, request));
    }

    @Operation(summary = "更新关系")
    @PutMapping("/relations/{id}")
    public Result<RelationVO> update(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long id,
                                     @Valid @RequestBody RelationRequest request) {
        return Result.ok(relationService.update(userId, id, request));
    }

    @Operation(summary = "删除关系")
    @DeleteMapping("/relations/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        relationService.delete(userId, id);
        return Result.ok();
    }
}
