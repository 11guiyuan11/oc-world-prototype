package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.TimelineShareRequest;
import com.ocreate.service.TimelineShareService;
import com.ocreate.vo.TimelineShareVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "时间轴分享")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class TimelineShareController {

    private final TimelineShareService timelineShareService;

    @Operation(summary = "获取时间轴分享设置")
    @GetMapping("/worlds/{worldId}/timeline-share")
    public Result<TimelineShareVO> get(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long worldId) {
        return Result.ok(timelineShareService.getSettings(userId, worldId));
    }

    @Operation(summary = "保存时间轴分享设置")
    @PutMapping("/worlds/{worldId}/timeline-share")
    public Result<TimelineShareVO> save(@RequestAttribute("userId") Long userId,
                                        @PathVariable Long worldId,
                                        @Valid @RequestBody TimelineShareRequest request) {
        return Result.ok(timelineShareService.saveSettings(userId, worldId, request));
    }
}
