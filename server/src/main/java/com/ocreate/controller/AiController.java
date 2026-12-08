package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.dto.AiCheckRequest;
import com.ocreate.dto.AiInspirationRequest;
import com.ocreate.dto.AiTimelineDraftRequest;
import com.ocreate.service.AiService;
import com.ocreate.vo.AiCheckResultVO;
import com.ocreate.vo.AiResultVO;
import com.ocreate.vo.AiTimelineDraftResultVO;
import com.ocreate.vo.AiUsageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI")
@RestController
@RequestMapping("/api/user/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @Operation(summary = "AI 一致性检查（2 点）")
    @PostMapping("/consistency-checks")
    public Result<AiCheckResultVO> check(@RequestAttribute("userId") Long userId,
                                         @Valid @RequestBody AiCheckRequest request) {
        return Result.ok(aiService.checkConsistency(userId, request));
    }

    @Operation(summary = "AI 灵感追问（1 点）")
    @PostMapping("/inspirations")
    public Result<AiResultVO> inspiration(@RequestAttribute("userId") Long userId,
                                          @Valid @RequestBody AiInspirationRequest request) {
        return Result.ok(aiService.inspiration(userId, request));
    }

    @Operation(summary = "AI 编年史事件草稿（2 点）")
    @PostMapping("/timeline-drafts")
    public Result<AiTimelineDraftResultVO> timelineDrafts(@RequestAttribute("userId") Long userId,
                                                          @Valid @RequestBody AiTimelineDraftRequest request) {
        return Result.ok(aiService.timelineDrafts(userId, request));
    }

    @Operation(summary = "AI 用量")
    @GetMapping("/usage")
    public Result<PageResult<AiUsageVO>> usage(@RequestAttribute("userId") Long userId,
                                               @RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size) {
        return Result.ok(aiService.usage(userId, current, size));
    }
}
