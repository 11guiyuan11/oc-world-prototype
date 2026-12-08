package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.ShareCardRequest;
import com.ocreate.service.ShareCardService;
import com.ocreate.vo.ShareCardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "展示卡")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class ShareCardController {

    private final ShareCardService shareCardService;

    @Operation(summary = "获取角色展示卡")
    @GetMapping("/characters/{characterId}/share-card")
    public Result<ShareCardVO> get(@RequestAttribute("userId") Long userId,
                                   @PathVariable Long characterId) {
        return Result.ok(shareCardService.getByCharacter(userId, characterId));
    }

    @Operation(summary = "保存角色展示卡")
    @PostMapping("/characters/{characterId}/share-card")
    public Result<ShareCardVO> save(@RequestAttribute("userId") Long userId,
                                    @PathVariable Long characterId,
                                    @Valid @RequestBody ShareCardRequest request) {
        return Result.ok(shareCardService.save(userId, characterId, request));
    }
}
