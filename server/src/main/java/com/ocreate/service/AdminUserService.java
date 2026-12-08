package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.entity.Character;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.SysUserToken;
import com.ocreate.entity.World;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.SysUserTokenMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.vo.AdminUserDetailVO;
import com.ocreate.vo.AdminUserVO;
import com.ocreate.vo.WorkspaceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final SysUserMapper userMapper;
    private final SysUserTokenMapper tokenMapper;
    private final WorkspaceMapper workspaceMapper;
    private final WorldMapper worldMapper;
    private final CharacterMapper characterMapper;
    private final WorkspaceService workspaceService;
    private final PasswordEncoder passwordEncoder;
    private final EntitlementService entitlementService;
    private final CreditService creditService;

    public PageResult<AdminUserVO> page(String keyword, String role, Integer status,
                                        long current, long size) {
        Page<SysUser> page = new Page<>(Math.max(current, 1), Math.min(Math.max(size, 1), 100));
        var wrapper = Wrappers.<SysUser>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getEmail, keyword.trim())
                    .or()
                    .like(SysUser::getPhone, keyword.trim())
                    .or()
                    .like(SysUser::getNickname, keyword.trim()));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role.trim().toUpperCase());
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        return PageResult.of(result.convert(this::toVO));
    }

    public AdminUserDetailVO detail(Long userId) {
        SysUser user = requireUser(userId);
        AdminUserDetailVO detail = new AdminUserDetailVO();
        detail.setUser(toVO(user));
        List<WorkspaceVO> workspaces = workspaceService.listForUser(userId);
        detail.setWorkspaces(workspaces);
        return detail;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long adminId, Long userId, Integer status) {
        SysUser user = requireUser(userId);
        if (user.getId().equals(adminId)) {
            throw new BusinessException(400, "ADMIN_4001", "不能禁用当前登录的管理员");
        }
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getStatus, status));
        if (Integer.valueOf(0).equals(status)) {
            incrementTokenVersion(user);
            revokeTokens(userId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = requireUser(userId);
        int nextVersion = (user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1;
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPassword, passwordEncoder.encode(newPassword))
                .set(SysUser::getTokenVersion, nextVersion)
                .set(SysUser::getFailedAttempts, 0)
                .set(SysUser::getLockedUntil, null));
        revokeTokens(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantLifetime(Long userId) {
        requireUser(userId);
        entitlementService.grantLifetime(userId, "ADMIN");
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantCredits(Long userId, int points, String remark) {
        requireUser(userId);
        creditService.grant(userId, points, remark);
    }

    private SysUser requireUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        return user;
    }

    private AdminUserVO toVO(SysUser user) {
        AdminUserVO vo = AdminUserVO.from(user);
        vo.setWorkspaceCount(workspaceMapper.selectCount(Wrappers.<com.ocreate.entity.Workspace>lambdaQuery()
                .eq(com.ocreate.entity.Workspace::getOwnerUserId, user.getId())));
        vo.setWorldCount(worldMapper.selectCount(Wrappers.<World>lambdaQuery()
                .eq(World::getUserId, user.getId())));
        vo.setCharacterCount(characterMapper.selectCount(Wrappers.<Character>lambdaQuery()
                .eq(Character::getUserId, user.getId())));
        vo.setPlanCode(entitlementService.hasLifetime(user.getId()) ? "LIFETIME" : "FREE");
        vo.setCreditBalance(creditService.getOrCreate(user.getId()).getBalance());
        return vo;
    }

    private void incrementTokenVersion(SysUser user) {
        int nextVersion = (user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1;
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getTokenVersion, nextVersion));
    }

    private void revokeTokens(Long userId) {
        tokenMapper.update(null, Wrappers.<SysUserToken>lambdaUpdate()
                .eq(SysUserToken::getUserId, userId)
                .set(SysUserToken::getRevoked, 1));
    }
}
