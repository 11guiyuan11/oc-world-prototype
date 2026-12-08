package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.TimelineEraRequest;
import com.ocreate.dto.TimelineEventRequest;
import com.ocreate.service.TimelineService;
import com.ocreate.vo.TimelineEraVO;
import com.ocreate.vo.TimelineEventVO;
import com.ocreate.vo.TimelineHistoryVO;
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

@Tag(name = "时间轴")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class TimelineController {

    private final TimelineService timelineService;

    @Operation(summary = "时间轴事件列表")
    @GetMapping("/worlds/{worldId}/timeline-events")
    public Result<List<TimelineEventVO>> list(@RequestAttribute("userId") Long userId,
                                              @PathVariable Long worldId,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Long characterId,
                                              @RequestParam(required = false) String eventType,
                                              @RequestParam(required = false) Long eraId,
                                              @RequestParam(required = false) Integer fromYear,
                                              @RequestParam(required = false) Integer toYear,
                                              @RequestParam(required = false) Boolean hasImage) {
        return Result.ok(timelineService.list(userId, worldId, keyword, characterId, eventType,
                eraId, fromYear, toYear, hasImage));
    }

    @Operation(summary = "时间轴事件详情")
    @GetMapping("/timeline-events/{id}")
    public Result<TimelineEventVO> get(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long id) {
        return Result.ok(timelineService.get(userId, id));
    }

    @Operation(summary = "创建时间轴事件")
    @PostMapping("/worlds/{worldId}/timeline-events")
    public Result<TimelineEventVO> create(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long worldId,
                                          @Valid @RequestBody TimelineEventRequest request) {
        return Result.ok(timelineService.create(userId, worldId, request));
    }

    @Operation(summary = "更新时间轴事件")
    @PutMapping("/timeline-events/{id}")
    public Result<TimelineEventVO> update(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long id,
                                          @Valid @RequestBody TimelineEventRequest request) {
        return Result.ok(timelineService.update(userId, id, request));
    }

    @Operation(summary = "删除时间轴事件")
    @DeleteMapping("/timeline-events/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @PathVariable Long id) {
        timelineService.delete(userId, id);
        return Result.ok();
    }

    @Operation(summary = "时间轴事件历史")
    @GetMapping("/timeline-events/{id}/history")
    public Result<List<TimelineHistoryVO>> history(@RequestAttribute("userId") Long userId,
                                                   @PathVariable Long id) {
        return Result.ok(timelineService.listHistory(userId, id));
    }

    @Operation(summary = "恢复时间轴事件历史")
    @PostMapping("/timeline-events/{id}/history/{historyId}/restore")
    public Result<TimelineEventVO> restore(@RequestAttribute("userId") Long userId,
                                           @PathVariable Long id,
                                           @PathVariable Long historyId) {
        return Result.ok(timelineService.restoreHistory(userId, id, historyId));
    }

    @Operation(summary = "纪元列表")
    @GetMapping("/worlds/{worldId}/timeline-eras")
    public Result<List<TimelineEraVO>> listEras(@RequestAttribute("userId") Long userId,
                                                @PathVariable Long worldId) {
        return Result.ok(timelineService.listEras(userId, worldId));
    }

    @Operation(summary = "创建纪元")
    @PostMapping("/worlds/{worldId}/timeline-eras")
    public Result<TimelineEraVO> createEra(@RequestAttribute("userId") Long userId,
                                           @PathVariable Long worldId,
                                           @Valid @RequestBody TimelineEraRequest request) {
        return Result.ok(timelineService.createEra(userId, worldId, request));
    }

    @Operation(summary = "更新纪元")
    @PutMapping("/timeline-eras/{id}")
    public Result<TimelineEraVO> updateEra(@RequestAttribute("userId") Long userId,
                                           @PathVariable Long id,
                                           @Valid @RequestBody TimelineEraRequest request) {
        return Result.ok(timelineService.updateEra(userId, id, request));
    }

    @Operation(summary = "删除纪元")
    @DeleteMapping("/timeline-eras/{id}")
    public Result<Void> deleteEra(@RequestAttribute("userId") Long userId,
                                  @PathVariable Long id) {
        timelineService.deleteEra(userId, id);
        return Result.ok();
    }
}
