package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.service.WorkspaceService;
import com.ocreate.vo.WorkspaceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "工作区")
@RestController
@RequestMapping("/api/user/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @Operation(summary = "我的工作区")
    @GetMapping
    public Result<List<WorkspaceVO>> list(@RequestAttribute("userId") Long userId) {
        return Result.ok(workspaceService.listForUser(userId));
    }
}
