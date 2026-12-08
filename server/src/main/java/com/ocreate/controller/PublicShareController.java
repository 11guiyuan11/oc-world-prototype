package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.service.ShareCardService;
import com.ocreate.vo.PublicShareVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "公开分享")
@RestController
@RequestMapping("/api/public/shares")
@RequiredArgsConstructor
public class PublicShareController {

    private final ShareCardService shareCardService;

    @Operation(summary = "公开分享页")
    @GetMapping("/{slug}")
    public Result<PublicShareVO> get(@PathVariable String slug) {
        return Result.ok(shareCardService.publicGet(slug));
    }
}
