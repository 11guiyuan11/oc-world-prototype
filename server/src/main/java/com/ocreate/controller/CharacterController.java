package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.dto.CharacterRequest;
import com.ocreate.service.CharacterService;
import com.ocreate.vo.CharacterFacetsVO;
import com.ocreate.vo.CharacterProfileVO;
import com.ocreate.vo.CharacterVO;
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

@Tag(name = "角色")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class CharacterController {

    private final CharacterService characterService;

    @Operation(summary = "角色分页")
    @GetMapping("/worlds/{worldId}/characters")
    public Result<PageResult<CharacterVO>> page(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long worldId,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String faction,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Boolean hasAvatar,
            @RequestParam(required = false) Boolean pinned,
            @RequestParam(defaultValue = "pinned") String sort,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "12") long size) {
        return Result.ok(characterService.page(userId, worldId, keyword, faction, tag,
                hasAvatar, pinned, sort, current, size));
    }

    @Operation(summary = "角色筛选面")
    @GetMapping("/worlds/{worldId}/character-facets")
    public Result<CharacterFacetsVO> facets(@RequestAttribute("userId") Long userId,
                                            @PathVariable Long worldId) {
        return Result.ok(characterService.facets(userId, worldId));
    }

    @Operation(summary = "角色档案详情")
    @GetMapping("/characters/{id}/profile")
    public Result<CharacterProfileVO> profile(@RequestAttribute("userId") Long userId,
                                              @PathVariable Long id) {
        return Result.ok(characterService.profile(userId, id));
    }

    @Operation(summary = "角色详情")
    @GetMapping("/characters/{id}")
    public Result<CharacterVO> get(@RequestAttribute("userId") Long userId,
                                   @PathVariable Long id) {
        return Result.ok(characterService.get(userId, id));
    }

    @Operation(summary = "创建角色")
    @PostMapping("/worlds/{worldId}/characters")
    public Result<CharacterVO> create(@RequestAttribute("userId") Long userId,
                                      @PathVariable Long worldId,
                                      @Valid @RequestBody CharacterRequest request) {
        return Result.ok(characterService.create(userId, worldId, request));
    }

    @Operation(summary = "更新角色")
    @PutMapping("/characters/{id}")
    public Result<CharacterVO> update(@RequestAttribute("userId") Long userId,
                                      @PathVariable Long id,
                                      @Valid @RequestBody CharacterRequest request) {
        return Result.ok(characterService.update(userId, id, request));
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/characters/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        characterService.delete(userId, id);
        return Result.ok();
    }
}
