package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.dto.WorldRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.World;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.vo.WorldVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class WorldService {

    private final WorldMapper worldMapper;
    private final CharacterMapper characterMapper;
    private final WorkspaceService workspaceService;

    public PageResult<WorldVO> page(Long userId, Long workspaceId, String keyword, long current, long size) {
        Workspace workspace = resolveWorkspace(userId, workspaceId);
        Page<World> page = new Page<>(normalizeCurrent(current), normalizeSize(size));
        var wrapper = Wrappers.<World>lambdaQuery()
                .eq(World::getWorkspaceId, workspace.getId())
                .orderByDesc(World::getUpdateTime);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(World::getName, keyword.trim())
                    .or()
                    .like(World::getTagline, keyword.trim()));
        }
        Page<World> result = worldMapper.selectPage(page, wrapper);
        return PageResult.of(result.convert(WorldVO::from));
    }

    public WorldVO get(Long userId, Long worldId) {
        return WorldVO.from(requireWorld(worldId, userId, false));
    }

    @Transactional(rollbackFor = Exception.class)
    public WorldVO create(Long userId, WorldRequest request) {
        Workspace workspace = request.getWorkspaceId() != null
                ? workspaceService.requireWorkspace(request.getWorkspaceId(), userId, true)
                : workspaceService.requireWorkspace(
                        workspaceService.defaultWorkspace(userId).getId(), userId, true);
        workspaceService.checkWorldQuota(workspace);

        World world = new World();
        world.setWorkspaceId(workspace.getId());
        world.setUserId(userId);
        world.setVisibility("PRIVATE");
        apply(world, request);
        worldMapper.insert(world);
        return WorldVO.from(worldMapper.selectById(world.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public WorldVO update(Long userId, Long worldId, WorldRequest request) {
        World world = requireWorld(worldId, userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        world.setVersion(request.getVersion());
        apply(world, request);
        int rows = worldMapper.updateById(world);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "世界观已被其他请求修改，请刷新后重试");
        }
        return WorldVO.from(worldMapper.selectById(worldId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long worldId) {
        requireWorld(worldId, userId, true);
        characterMapper.delete(Wrappers.<Character>lambdaQuery().eq(Character::getWorldId, worldId));
        worldMapper.deleteById(worldId);
    }

    public World requireWorld(Long worldId, Long userId, boolean write) {
        World world = worldMapper.selectById(worldId);
        if (world == null) {
            throw new BusinessException(404, "DATA_6002", "世界观不存在");
        }
        workspaceService.requireWorkspace(world.getWorkspaceId(), userId, write);
        return world;
    }

    private Workspace resolveWorkspace(Long userId, Long workspaceId) {
        if (workspaceId == null) {
            return workspaceService.defaultWorkspace(userId);
        }
        return workspaceService.requireWorkspace(workspaceId, userId, false);
    }

    private void apply(World world, WorldRequest request) {
        world.setName(request.getName().trim());
        world.setTagline(request.getTagline());
        world.setGenreTags(request.getGenreTags());
        world.setEra(request.getEra());
        world.setCalendarName(request.getCalendarName());
        world.setCalendarStart(request.getCalendarStart());
        world.setCoverUrl(request.getCoverUrl());
        world.setDescription(request.getDescription());
        if (request.getVisibility() != null) {
            world.setVisibility(request.getVisibility());
        }
    }

    private long normalizeCurrent(long current) {
        return Math.max(current, 1);
    }

    private long normalizeSize(long size) {
        return Math.min(Math.max(size, 1), 100);
    }
}
