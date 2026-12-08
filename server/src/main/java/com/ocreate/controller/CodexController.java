package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.CodexRequest;
import com.ocreate.service.CodexService;
import com.ocreate.vo.CodexEntryVO;
import com.ocreate.vo.CodexFacetsVO;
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

@Tag(name = "图鉴")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class CodexController {

    private final CodexService codexService;

    @Operation(summary = "图鉴列表")
    @GetMapping("/worlds/{worldId}/codex-entries")
    public Result<List<CodexEntryVO>> list(@RequestAttribute("userId") Long userId,
                                           @PathVariable Long worldId,
                                           @RequestParam(defaultValue = "") String category,
                                           @RequestParam(defaultValue = "") String keyword,
                                           @RequestParam(defaultValue = "") String tag,
                                           @RequestParam(defaultValue = "pinned") String sort) {
        return Result.ok(codexService.list(userId, worldId, category, keyword, tag, sort));
    }

    @Operation(summary = "图鉴筛选面")
    @GetMapping("/worlds/{worldId}/codex-facets")
    public Result<CodexFacetsVO> facets(@RequestAttribute("userId") Long userId,
                                        @PathVariable Long worldId) {
        return Result.ok(codexService.facets(userId, worldId));
    }

    @Operation(summary = "创建图鉴条目")
    @PostMapping("/worlds/{worldId}/codex-entries")
    public Result<CodexEntryVO> create(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long worldId,
                                       @Valid @RequestBody CodexRequest request) {
        return Result.ok(codexService.create(userId, worldId, request));
    }

    @Operation(summary = "更新图鉴条目")
    @PutMapping("/codex-entries/{id}")
    public Result<CodexEntryVO> update(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody CodexRequest request) {
        return Result.ok(codexService.update(userId, id, request));
    }

    @Operation(summary = "删除图鉴条目")
    @DeleteMapping("/codex-entries/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        codexService.delete(userId, id);
        return Result.ok();
    }
}
