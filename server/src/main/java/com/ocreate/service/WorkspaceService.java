package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.entity.Workspace;
import com.ocreate.entity.WorkspaceMember;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.mapper.WorkspaceMemberMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.vo.WorkspaceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceMapper workspaceMapper;
    private final WorkspaceMemberMapper memberMapper;
    private final WorldMapper worldMapper;
    private final CharacterMapper characterMapper;
    private final PlanLimitService planLimitService;

    public List<WorkspaceVO> listForUser(Long userId) {
        List<WorkspaceMember> members = memberMapper.selectList(
                Wrappers.<WorkspaceMember>lambdaQuery().eq(WorkspaceMember::getUserId, userId));
        List<WorkspaceVO> result = new ArrayList<>();
        for (WorkspaceMember member : members) {
            Workspace workspace = workspaceMapper.selectById(member.getWorkspaceId());
            if (workspace == null) {
                continue;
            }
            long worldCount = worldMapper.selectCount(
                    Wrappers.<com.ocreate.entity.World>lambdaQuery()
                            .eq(com.ocreate.entity.World::getWorkspaceId, workspace.getId()));
            result.add(WorkspaceVO.from(workspace, member.getRole(), worldCount));
        }
        result.sort(Comparator
                .comparing((WorkspaceVO vo) -> !"PERSONAL".equals(vo.getType()))
                .thenComparing(WorkspaceVO::getId));
        return result;
    }

    public Workspace defaultWorkspace(Long userId) {
        List<WorkspaceMember> members = memberMapper.selectList(
                Wrappers.<WorkspaceMember>lambdaQuery().eq(WorkspaceMember::getUserId, userId));
        Workspace fallback = null;
        for (WorkspaceMember member : members) {
            Workspace workspace = workspaceMapper.selectById(member.getWorkspaceId());
            if (workspace == null) {
                continue;
            }
            if ("PERSONAL".equals(workspace.getType())) {
                return workspace;
            }
            if (fallback == null) {
                fallback = workspace;
            }
        }
        if (fallback == null) {
            throw new BusinessException(404, "WORKSPACE_4001", "当前账号没有可用工作区");
        }
        return fallback;
    }

    public Workspace requireWorkspace(Long workspaceId, Long userId, boolean write) {
        Workspace workspace = workspaceMapper.selectById(workspaceId);
        if (workspace == null) {
            throw new BusinessException(404, "WORKSPACE_4002", "工作区不存在");
        }
        WorkspaceMember member = memberMapper.selectOne(Wrappers.<WorkspaceMember>lambdaQuery()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                .eq(WorkspaceMember::getUserId, userId)
                .last("LIMIT 1"));
        if (member == null) {
            throw new BusinessException(403, "PERM_2001", "没有该工作区的访问权限");
        }
        if (write && "VIEWER".equals(member.getRole())) {
            throw new BusinessException(403, "PERM_2003", "只读成员不能修改内容");
        }
        return workspace;
    }

    public void checkWorldQuota(Workspace workspace) {
        PlanLimitService.PlanLimits limits = planLimitService.limits(workspace.getPlanCode());
        if (limits.maxWorlds() < 0) {
            return;
        }
        long count = worldMapper.selectCount(Wrappers.<com.ocreate.entity.World>lambdaQuery()
                .eq(com.ocreate.entity.World::getWorkspaceId, workspace.getId()));
        if (count >= limits.maxWorlds()) {
            throw new BusinessException(400, "PLAN_3001",
                    "免费版最多创建 " + limits.maxWorlds() + " 个世界观，升级买断可解锁无限世界观");
        }
    }

    public void checkCharacterQuota(Workspace workspace, Long worldId) {
        PlanLimitService.PlanLimits limits = planLimitService.limits(workspace.getPlanCode());
        if (limits.maxCharacters() < 0) {
            return;
        }
        long count = characterMapper.selectCount(Wrappers.<com.ocreate.entity.Character>lambdaQuery()
                .eq(com.ocreate.entity.Character::getWorldId, worldId));
        if (count >= limits.maxCharacters()) {
            throw new BusinessException(400, "PLAN_3001",
                    "免费版每个世界最多 " + limits.maxCharacters() + " 个角色，升级买断可解锁无限角色");
        }
    }

    public WorkspaceVO toVO(Workspace workspace, String role) {
        long worldCount = worldMapper.selectCount(Wrappers.<com.ocreate.entity.World>lambdaQuery()
                .eq(com.ocreate.entity.World::getWorkspaceId, workspace.getId()));
        return WorkspaceVO.from(workspace, role, worldCount);
    }
}
