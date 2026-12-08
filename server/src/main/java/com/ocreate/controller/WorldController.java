package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.dto.WorldRequest;
import com.ocreate.service.WorldService;
import com.ocreate.vo.WorldVO;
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

@Tag(name = "世界观")
@RestController
@RequestMapping("/api/user/worlds")
@RequiredArgsConstructor
public class WorldController {

    private final WorldService worldService;

    @Operation(summary = "世界观分页")
    @GetMapping
    public Result<PageResult<WorldVO>> page(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) Long workspaceId,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "12") long size) {
        return Result.ok(worldService.page(userId, workspaceId, keyword, current, size));
    }

    @Operation(summary = "世界观详情")
    @GetMapping("/{id}")
    public Result<WorldVO> get(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        return Result.ok(worldService.get(userId, id));
    }

    @Operation(summary = "创建世界观")
    @PostMapping
    public Result<WorldVO> create(@RequestAttribute("userId") Long userId,
                                  @Valid @RequestBody WorldRequest request) {
        return Result.ok(worldService.create(userId, request));
    }

    @Operation(summary = "更新世界观")
    @PutMapping("/{id}")
    public Result<WorldVO> update(@RequestAttribute("userId") Long userId,
                                  @PathVariable Long id,
                                  @Valid @RequestBody WorldRequest request) {
        return Result.ok(worldService.update(userId, id, request));
    }

    @Operation(summary = "删除世界观")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        worldService.delete(userId, id);
        return Result.ok();
    }
}
