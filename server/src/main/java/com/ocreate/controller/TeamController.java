package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.dto.CreateTeamRequest;
import com.ocreate.dto.InviteMemberRequest;
import com.ocreate.dto.UpdateMemberRoleRequest;
import com.ocreate.service.TeamService;
import com.ocreate.vo.AcceptInvitationVO;
import com.ocreate.vo.InvitationVO;
import com.ocreate.vo.TeamMemberVO;
import com.ocreate.vo.WorkspaceVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "团队")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @Operation(summary = "创建团队工作区")
    @PostMapping("/teams")
    public Result<WorkspaceVO> createTeam(@RequestAttribute("userId") Long userId,
                                          @Valid @RequestBody CreateTeamRequest request) {
        return Result.ok(teamService.createTeam(userId, request));
    }

    @Operation(summary = "团队成员")
    @GetMapping("/workspaces/{workspaceId}/members")
    public Result<List<TeamMemberVO>> members(@RequestAttribute("userId") Long userId,
                                              @PathVariable Long workspaceId) {
        return Result.ok(teamService.members(workspaceId, userId));
    }

    @Operation(summary = "邀请成员")
    @PostMapping("/workspaces/{workspaceId}/invitations")
    public Result<InvitationVO> invite(@RequestAttribute("userId") Long userId,
                                       @PathVariable Long workspaceId,
                                       @Valid @RequestBody InviteMemberRequest request) {
        return Result.ok(teamService.invite(workspaceId, userId, request));
    }

    @Operation(summary = "接受邀请")
    @PostMapping("/invitations/{token}/accept")
    public Result<AcceptInvitationVO> accept(@RequestAttribute("userId") Long userId,
                                             @PathVariable String token) {
        return Result.ok(teamService.accept(userId, token));
    }

    @Operation(summary = "修改成员角色")
    @PutMapping("/workspaces/{workspaceId}/members/{userId}")
    public Result<Void> updateRole(@RequestAttribute("userId") Long operatorId,
                                   @PathVariable Long workspaceId,
                                   @PathVariable Long userId,
                                   @Valid @RequestBody UpdateMemberRoleRequest request) {
        teamService.updateRole(workspaceId, operatorId, userId, request.getRole());
        return Result.ok();
    }

    @Operation(summary = "移除成员")
    @DeleteMapping("/workspaces/{workspaceId}/members/{userId}")
    public Result<Void> removeMember(@RequestAttribute("userId") Long operatorId,
                                     @PathVariable Long workspaceId,
                                     @PathVariable Long userId) {
        teamService.removeMember(workspaceId, operatorId, userId);
        return Result.ok();
    }
}
