package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.ProfileUpdateRequest;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.vo.AccountVO;
import com.ocreate.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final SysUserMapper userMapper;
    private final WorkspaceService workspaceService;
    private final EntitlementService entitlementService;
    private final CreditService creditService;
    private final WorldMapper worldMapper;
    private final CharacterMapper characterMapper;
    private final AssetService assetService;

    public AccountVO account(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        AccountVO vo = new AccountVO();
        vo.setUser(UserVO.from(user));
        vo.setEntitlement(entitlementService.current(userId));
        vo.setPlanCode(entitlementService.hasLifetime(userId) ? "LIFETIME" : "FREE");
        vo.setCredits(creditService.balance(userId));
        vo.setWorkspaces(workspaceService.listForUser(userId));

        Workspace personal = null;
        for (var workspace : vo.getWorkspaces()) {
            if ("PERSONAL".equals(workspace.getType())) {
                personal = workspaceService.defaultWorkspace(userId);
                break;
            }
        }
        if (personal != null) {
            vo.setStorageUsed(personal.getStorageUsed());
            vo.setStorageLimit(personal.getStorageLimit());
        }
        vo.setWorkspaceCount((long) vo.getWorkspaces().size());
        vo.setWorldCount(worldMapper.selectCount(Wrappers.<com.ocreate.entity.World>lambdaQuery()
                .eq(com.ocreate.entity.World::getUserId, userId)));
        vo.setCharacterCount(characterMapper.selectCount(Wrappers.<com.ocreate.entity.Character>lambdaQuery()
                .eq(com.ocreate.entity.Character::getUserId, userId)));
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserVO updateProfile(Long userId, ProfileUpdateRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        String oldAvatarUrl = user.getAvatarUrl();
        String oldHomeBackground = user.getHomeBackground();
        var update = Wrappers.<SysUser>lambdaUpdate().eq(SysUser::getId, userId);
        if (StringUtils.hasText(request.getNickname())) {
            update.set(SysUser::getNickname, request.getNickname().trim());
        }
        if (request.getAvatarUrl() != null) {
            update.set(SysUser::getAvatarUrl, request.getAvatarUrl());
        }
        if (request.getThemeColor() != null) {
            update.set(SysUser::getThemeColor, request.getThemeColor());
        }
        if (request.getHomeBackground() != null) {
            update.set(SysUser::getHomeBackground,
                    StringUtils.hasText(request.getHomeBackground()) ? request.getHomeBackground() : null);
        }
        userMapper.update(null, update);
        UserVO result = UserVO.from(userMapper.selectById(userId));
        if (request.getAvatarUrl() != null && !request.getAvatarUrl().equals(oldAvatarUrl)) {
            assetService.deleteByUrl(userId, oldAvatarUrl);
        }
        if (request.getHomeBackground() != null && !request.getHomeBackground().equals(oldHomeBackground)) {
            assetService.deleteByUrl(userId, oldHomeBackground);
        }
        return result;
    }
}
