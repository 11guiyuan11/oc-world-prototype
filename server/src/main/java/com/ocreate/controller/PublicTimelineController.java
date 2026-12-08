package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.service.TimelineShareService;
import com.ocreate.vo.PublicTimelineVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "公开时间轴")
@RestController
@RequestMapping("/api/public/timelines")
@RequiredArgsConstructor
public class PublicTimelineController {

    private final TimelineShareService timelineShareService;

    @Operation(summary = "公开只读时间轴")
    @GetMapping("/{slug}")
    public Result<PublicTimelineVO> get(@PathVariable String slug) {
        return Result.ok(timelineShareService.publicGet(slug));
    }
}
