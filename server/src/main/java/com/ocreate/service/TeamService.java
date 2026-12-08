package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.CreateTeamRequest;
import com.ocreate.dto.InviteMemberRequest;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.Workspace;
import com.ocreate.entity.WorkspaceInvitation;
import com.ocreate.entity.WorkspaceMember;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.WorkspaceInvitationMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.mapper.WorkspaceMemberMapper;
import com.ocreate.vo.AcceptInvitationVO;
import com.ocreate.vo.InvitationVO;
import com.ocreate.vo.TeamMemberVO;
import com.ocreate.vo.WorkspaceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {

    private static final int MAX_MEMBERS = 5;
    private static final long TEAM_STORAGE = 5368709120L;

    private final WorkspaceMapper workspaceMapper;
    private final WorkspaceMemberMapper memberMapper;
    private final WorkspaceInvitationMapper invitationMapper;
    private final SysUserMapper userMapper;
    private final WorkspaceService workspaceService;
    private final EntitlementService entitlementService;

    @Transactional(rollbackFor = Exception.class)
    public WorkspaceVO createTeam(Long userId, CreateTeamRequest request) {
        if (!entitlementService.hasLifetime(userId)) {
            throw new BusinessException(403, "PLAN_3001", "团队协作需要买断版，请联系管理员开通");
        }
        long count = workspaceMapper.selectCount(Wrappers.<Workspace>lambdaQuery()
                .eq(Workspace::getOwnerUserId, userId)
                .eq(Workspace::getType, "TEAM"));
        if (count >= 1) {
            throw new BusinessException(400, "TEAM_4001", "每个账号最多创建 1 个团队工作区");
        }
        Workspace workspace = new Workspace();
        workspace.setType("TEAM");
        workspace.setOwnerUserId(userId);
        workspace.setName(request.getName().trim());
        workspace.setPlanCode("LIFETIME");
        workspace.setStorageUsed(0L);
        workspace.setStorageLimit(TEAM_STORAGE);
        workspaceMapper.insert(workspace);

        WorkspaceMember owner = new WorkspaceMember();
        owner.setWorkspaceId(workspace.getId());
        owner.setUserId(userId);
        owner.setRole("OWNER");
        memberMapper.insert(owner);
        return workspaceService.toVO(workspace, "OWNER");
    }

    public List<TeamMemberVO> members(Long workspaceId, Long userId) {
        workspaceService.requireWorkspace(workspaceId, userId, false);
        List<WorkspaceMember> members = memberMapper.selectList(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId));
        return members.stream()
                .sorted(Comparator.comparing((WorkspaceMember member) -> !"OWNER".equals(member.getRole())))
                .map(member -> {
                    SysUser user = userMapper.selectById(member.getUserId());
                    TeamMemberVO vo = new TeamMemberVO();
                    vo.setUserId(member.getUserId());
                    vo.setEmail(user == null ? "" : user.getEmail());
                    vo.setNickname(user == null ? "已注销用户" : user.getNickname());
                    vo.setRole(member.getRole());
                    vo.setJoinedAt(member.getCreateTime());
                    return vo;
                })
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public InvitationVO invite(Long workspaceId, Long operatorId, InviteMemberRequest request) {
        Workspace workspace = requireManage(workspaceId, operatorId);
        if (!entitlementService.hasLifetime(workspace.getOwnerUserId())) {
            throw new BusinessException(403, "PLAN_3001", "团队协作需要买断版");
        }
        long memberCount = memberMapper.selectCount(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId));
        if (memberCount >= MAX_MEMBERS) {
            throw new BusinessException(400, "TEAM_4002", "团队最多 5 个席位，已满");
        }
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        SysUser invitedUser = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getEmail, email)
                .last("LIMIT 1"));
        if (invitedUser != null) {
            Long exists = memberMapper.selectCount(Wrappers.<WorkspaceMember>lambdaQuery()
                    .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                    .eq(WorkspaceMember::getUserId, invitedUser.getId()));
            if (exists != null && exists > 0) {
                throw new BusinessException(400, "TEAM_4003", "该用户已经是团队成员");
            }
        }

        String rawToken = UUID.randomUUID().toString().replace("-", "");
        WorkspaceInvitation invitation = new WorkspaceInvitation();
        invitation.setWorkspaceId(workspaceId);
        invitation.setEmail(email);
        invitation.setRole(request.getRole() == null ? "EDITOR" : request.getRole());
        invitation.setTokenHash(sha256(rawToken));
        invitation.setInvitedBy(operatorId);
        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));
        invitationMapper.insert(invitation);

        InvitationVO vo = new InvitationVO();
        vo.setEmail(email);
        vo.setRole(invitation.getRole());
        vo.setInviteToken(rawToken);
        vo.setInvitePath("/invite/" + rawToken);
        vo.setExpiresAt(invitation.getExpiresAt());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public AcceptInvitationVO accept(Long userId, String rawToken) {
        WorkspaceInvitation invitation = invitationMapper.selectOne(Wrappers.<WorkspaceInvitation>lambdaQuery()
                .eq(WorkspaceInvitation::getTokenHash, sha256(rawToken))
                .isNull(WorkspaceInvitation::getAcceptedAt)
                .gt(WorkspaceInvitation::getExpiresAt, LocalDateTime.now())
                .last("LIMIT 1"));
        if (invitation == null) {
            throw new BusinessException(404, "TEAM_4004", "邀请链接不存在或已过期");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        if (!user.getEmail().equalsIgnoreCase(invitation.getEmail())) {
            throw new BusinessException(403, "TEAM_4005", "请使用被邀请的邮箱登录后再接受邀请");
        }
        Workspace workspace = workspaceMapper.selectById(invitation.getWorkspaceId());
        if (workspace == null) {
            throw new BusinessException(404, "WORKSPACE_4002", "工作区不存在");
        }
        WorkspaceMember exists = memberMapper.selectOne(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspace.getId())
                .eq(WorkspaceMember::getUserId, userId)
                .last("LIMIT 1"));
        if (exists == null) {
            long memberCount = memberMapper.selectCount(Wrappers.<WorkspaceMember>lambdaQuery()
                    .eq(WorkspaceMember::getWorkspaceId, workspace.getId()));
            if (memberCount >= MAX_MEMBERS) {
                throw new BusinessException(400, "TEAM_4002", "团队最多 5 个席位，已满");
            }
            WorkspaceMember member = new WorkspaceMember();
            member.setWorkspaceId(workspace.getId());
            member.setUserId(userId);
            member.setRole(invitation.getRole());
            memberMapper.insert(member);
        }
        invitation.setAcceptedAt(LocalDateTime.now());
        invitationMapper.updateById(invitation);

        AcceptInvitationVO vo = new AcceptInvitationVO();
        vo.setWorkspaceId(workspace.getId());
        vo.setWorkspaceName(workspace.getName());
        vo.setRole(invitation.getRole());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long workspaceId, Long operatorId, Long targetUserId, String role) {
        requireManage(workspaceId, operatorId);
        WorkspaceMember target = memberMapper.selectOne(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                .eq(WorkspaceMember::getUserId, targetUserId)
                .last("LIMIT 1"));
        if (target == null) {
            throw new BusinessException(404, "TEAM_4006", "成员不存在");
        }
        if ("OWNER".equals(target.getRole())) {
            throw new BusinessException(400, "TEAM_4007", "不能修改团队所有者角色");
        }
        if (!List.of("ADMIN", "EDITOR", "VIEWER").contains(role)) {
            throw new BusinessException(400, "TEAM_4008", "角色不合法");
        }
        target.setRole(role);
        memberMapper.updateById(target);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long workspaceId, Long operatorId, Long targetUserId) {
        requireManage(workspaceId, operatorId);
        if (operatorId.equals(targetUserId)) {
            throw new BusinessException(400, "TEAM_4009", "不能移除自己");
        }
        WorkspaceMember target = memberMapper.selectOne(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                .eq(WorkspaceMember::getUserId, targetUserId)
                .last("LIMIT 1"));
        if (target == null) {
            throw new BusinessException(404, "TEAM_4006", "成员不存在");
        }
        if ("OWNER".equals(target.getRole())) {
            throw new BusinessException(400, "TEAM_4007", "不能移除团队所有者");
        }
        memberMapper.deleteById(target.getId());
    }

    private Workspace requireManage(Long workspaceId, Long userId) {
        Workspace workspace = workspaceService.requireWorkspace(workspaceId, userId, true);
        WorkspaceMember member = memberMapper.selectOne(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                .eq(WorkspaceMember::getUserId, userId)
                .last("LIMIT 1"));
        if (member == null || !List.of("OWNER", "ADMIN").contains(member.getRole())) {
            throw new BusinessException(403, "PERM_2004", "只有团队所有者或管理员可以管理成员");
        }
        return workspace;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
