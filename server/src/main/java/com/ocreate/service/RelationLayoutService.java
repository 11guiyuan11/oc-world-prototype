package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.NodePosition;
import com.ocreate.dto.RelationLayoutRequest;
import com.ocreate.entity.RelationLayout;
import com.ocreate.entity.RelationLayoutHistory;
import com.ocreate.entity.Character;
import com.ocreate.entity.SysUser;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.RelationLayoutHistoryMapper;
import com.ocreate.mapper.RelationLayoutMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.vo.RelationLayoutHistoryVO;
import com.ocreate.vo.RelationLayoutVO;
import com.ocreate.websocket.RelationLayoutSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RelationLayoutService {

    public static final String SCOPE_TEAM = "TEAM";
    public static final String SCOPE_PERSONAL = "PERSONAL";
    public static final String VIEW_2D = "2D";
    public static final String VIEW_3D = "3D";

    private final RelationLayoutMapper layoutMapper;
    private final RelationLayoutHistoryMapper historyMapper;
    private final SysUserMapper userMapper;
    private final CharacterMapper characterMapper;
    private final WorldService worldService;
    private final RelationLayoutSocketHandler socketHandler;

    public RelationLayoutVO get(Long worldId, Long userId, String view, String scope) {
        worldService.requireWorld(worldId, userId, false);
        String normalizedView = normalizeView(view);
        String normalizedScope = normalizeScope(scope);
        RelationLayout layout = find(worldId, normalizedView, normalizedScope, userKey(normalizedScope, userId));
        return layout == null
                ? empty(worldId, normalizedView, normalizedScope, userId)
                : toVO(layout);
    }

    @Transactional(rollbackFor = Exception.class)
    public RelationLayoutVO save(Long worldId, Long userId, String view, String scope,
                                 RelationLayoutRequest request) {
        worldService.requireWorld(worldId, userId, true);
        String normalizedView = normalizeView(view);
        String normalizedScope = normalizeScope(scope);
        validate(worldId, normalizedView, request.getPositions(), request.getPinnedIds());

        RelationLayout layout = find(worldId, normalizedView, normalizedScope, userKey(normalizedScope, userId));
        if (layout == null) {
            layout = new RelationLayout();
            layout.setWorldId(worldId);
            layout.setViewType(normalizedView);
            layout.setScope(normalizedScope);
            layout.setUserId(userKey(normalizedScope, userId));
            layout.setPositions(request.getPositions());
            layout.setPinnedIds(safePins(request.getPinnedIds()));
            layout.setUpdatedBy(userId);
            layout.setVersion(0);
            layoutMapper.insert(layout);
        } else {
            if (request.getVersion() == null || !request.getVersion().equals(layout.getVersion())) {
                throw new BusinessException(409, "DATA_6001", "布局已被其他成员更新，请刷新后重试");
            }
            layout.setPositions(request.getPositions());
            layout.setPinnedIds(safePins(request.getPinnedIds()));
            layout.setUpdatedBy(userId);
            int rows = layoutMapper.updateById(layout);
            if (rows == 0) {
                throw new BusinessException(409, "DATA_6001", "布局已被其他成员更新，请刷新后重试");
            }
            layout = layoutMapper.selectById(layout.getId());
        }
        insertHistory(layout, userId);
        RelationLayoutVO vo = toVO(layout);
        socketHandler.broadcast(worldId, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void reset(Long worldId, Long userId, String view, String scope) {
        worldService.requireWorld(worldId, userId, true);
        String normalizedView = normalizeView(view);
        String normalizedScope = normalizeScope(scope);
        layoutMapper.delete(Wrappers.<RelationLayout>lambdaQuery()
                .eq(RelationLayout::getWorldId, worldId)
                .eq(RelationLayout::getViewType, normalizedView)
                .eq(RelationLayout::getScope, normalizedScope)
                .eq(RelationLayout::getUserId, userKey(normalizedScope, userId)));
        RelationLayoutVO empty = empty(worldId, normalizedView, normalizedScope, userId);
        empty.setUpdatedBy(userId);
        socketHandler.broadcast(worldId, empty);
    }

    public List<RelationLayoutHistoryVO> history(Long worldId, Long userId, String view, String scope) {
        worldService.requireWorld(worldId, userId, false);
        String normalizedView = normalizeView(view);
        String normalizedScope = normalizeScope(scope);
        List<RelationLayoutHistory> rows = historyMapper.selectList(
                Wrappers.<RelationLayoutHistory>lambdaQuery()
                        .eq(RelationLayoutHistory::getWorldId, worldId)
                        .eq(RelationLayoutHistory::getViewType, normalizedView)
                        .eq(RelationLayoutHistory::getScope, normalizedScope)
                        .eq(RelationLayoutHistory::getUserId, userKey(normalizedScope, userId))
                        .orderByDesc(RelationLayoutHistory::getId)
                        .last("LIMIT 40"));
        List<RelationLayoutHistoryVO> result = new ArrayList<>();
        for (RelationLayoutHistory row : rows) {
            RelationLayoutHistoryVO vo = new RelationLayoutHistoryVO();
            vo.setId(row.getId());
            vo.setWorldId(row.getWorldId());
            vo.setViewType(row.getViewType());
            vo.setScope(row.getScope());
            vo.setUserId(row.getUserId());
            vo.setPositions(row.getPositions());
            vo.setPinnedIds(row.getPinnedIds());
            vo.setVersion(row.getVersion());
            vo.setCreatedBy(row.getCreatedBy());
            vo.setCreateTime(row.getCreateTime());
            SysUser user = userMapper.selectById(row.getCreatedBy());
            vo.setCreatedByName(user == null ? "已注销用户" : user.getNickname());
            result.add(vo);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public RelationLayoutVO restore(Long worldId, Long userId, String view, String scope, Long historyId) {
        worldService.requireWorld(worldId, userId, true);
        String normalizedView = normalizeView(view);
        String normalizedScope = normalizeScope(scope);
        RelationLayoutHistory history = historyMapper.selectById(historyId);
        if (history == null
                || !worldId.equals(history.getWorldId())
                || !normalizedView.equals(history.getViewType())
                || !normalizedScope.equals(history.getScope())
                || userKey(normalizedScope, userId) != history.getUserId().longValue()) {
            throw new BusinessException(404, "LAYOUT_4003", "历史布局不存在");
        }
        RelationLayout layout = find(worldId, normalizedView, normalizedScope, userKey(normalizedScope, userId));
        if (layout == null) {
            layout = new RelationLayout();
            layout.setWorldId(worldId);
            layout.setViewType(normalizedView);
            layout.setScope(normalizedScope);
            layout.setUserId(userKey(normalizedScope, userId));
            layout.setPositions(history.getPositions());
            layout.setPinnedIds(history.getPinnedIds());
            layout.setUpdatedBy(userId);
            layout.setVersion(0);
            layoutMapper.insert(layout);
        } else {
            layout.setPositions(history.getPositions());
            layout.setPinnedIds(history.getPinnedIds());
            layout.setUpdatedBy(userId);
            int rows = layoutMapper.updateById(layout);
            if (rows == 0) {
                throw new BusinessException(409, "DATA_6001", "布局已被其他成员更新，请刷新后重试");
            }
            layout = layoutMapper.selectById(layout.getId());
        }
        insertHistory(layout, userId);
        RelationLayoutVO vo = toVO(layout);
        socketHandler.broadcast(worldId, vo);
        return vo;
    }

    private void insertHistory(RelationLayout layout, Long userId) {
        RelationLayoutHistory history = new RelationLayoutHistory();
        history.setWorldId(layout.getWorldId());
        history.setViewType(layout.getViewType());
        history.setScope(layout.getScope());
        history.setUserId(layout.getUserId());
        history.setPositions(layout.getPositions());
        history.setPinnedIds(layout.getPinnedIds());
        history.setVersion(layout.getVersion());
        history.setCreatedBy(userId);
        historyMapper.insert(history);
    }

    private RelationLayout find(Long worldId, String viewType, String scope, long key) {
        return layoutMapper.selectOne(Wrappers.<RelationLayout>lambdaQuery()
                .eq(RelationLayout::getWorldId, worldId)
                .eq(RelationLayout::getViewType, viewType)
                .eq(RelationLayout::getScope, scope)
                .eq(RelationLayout::getUserId, key)
                .last("LIMIT 1"));
    }

    private void validate(Long worldId, String viewType, Map<Long, NodePosition> positions, List<Long> pinnedIds) {
        List<Long> ids = new ArrayList<>(positions.keySet());
        if (pinnedIds != null) {
            pinnedIds.forEach(id -> {
                if (id != null && !ids.contains(id)) {
                    ids.add(id);
                }
            });
        }
        if (!ids.isEmpty()) {
            long validCount = characterMapper.selectCount(
                    Wrappers.<Character>lambdaQuery()
                            .eq(Character::getWorldId, worldId)
                            .in(Character::getId, ids));
            if (validCount != ids.size()) {
                throw new BusinessException(400, "LAYOUT_4001", "布局中包含不属于该世界的角色");
            }
        }
        for (Map.Entry<Long, NodePosition> entry : positions.entrySet()) {
            if (entry.getKey() == null || entry.getKey() <= 0) {
                throw new BusinessException(400, "LAYOUT_4001", "角色 ID 不合法");
            }
            NodePosition point = entry.getValue();
            if (point == null
                    || !Double.isFinite(point.getX())
                    || !Double.isFinite(point.getY())
                    || !Double.isFinite(point.getZ())) {
                throw new BusinessException(400, "LAYOUT_4002", "布局坐标不合法");
            }
            if (Math.abs(point.getX()) > (VIEW_2D.equals(viewType) ? 2000 : 30)
                    || Math.abs(point.getY()) > (VIEW_2D.equals(viewType) ? 2000 : 30)
                    || Math.abs(point.getZ()) > (VIEW_2D.equals(viewType) ? 2000 : 30)) {
                throw new BusinessException(400, "LAYOUT_4002", "布局坐标超出范围");
            }
        }
        if (pinnedIds != null) {
            for (Long id : pinnedIds) {
                if (id == null || id <= 0) {
                    throw new BusinessException(400, "LAYOUT_4001", "钉住角色 ID 不合法");
                }
            }
        }
    }

    private List<Long> safePins(List<Long> pinnedIds) {
        return pinnedIds == null ? new ArrayList<>() : new ArrayList<>(pinnedIds);
    }

    private String normalizeScope(String scope) {
        if (scope == null || scope.isBlank()) {
            return SCOPE_TEAM;
        }
        String value = scope.trim().toUpperCase();
        if (!SCOPE_TEAM.equals(value) && !SCOPE_PERSONAL.equals(value)) {
            throw new BusinessException(400, "LAYOUT_4004", "布局范围不合法");
        }
        return value;
    }

    private String normalizeView(String view) {
        if (view == null || view.isBlank()) {
            return VIEW_3D;
        }
        String value = view.trim().toUpperCase();
        if (!VIEW_2D.equals(value) && !VIEW_3D.equals(value)) {
            throw new BusinessException(400, "LAYOUT_4005", "布局视图不合法");
        }
        return value;
    }

    private long userKey(String scope, Long userId) {
        return SCOPE_PERSONAL.equals(scope) ? userId : 0L;
    }

    private RelationLayoutVO empty(Long worldId, String viewType, String scope, Long userId) {
        RelationLayoutVO vo = new RelationLayoutVO();
        vo.setWorldId(worldId);
        vo.setViewType(viewType);
        vo.setScope(scope);
        vo.setUserId(SCOPE_PERSONAL.equals(scope) ? userId : 0L);
        vo.setPositions(new HashMap<>());
        vo.setPinnedIds(new ArrayList<>());
        vo.setVersion(0);
        return vo;
    }

    private RelationLayoutVO toVO(RelationLayout layout) {
        RelationLayoutVO vo = new RelationLayoutVO();
        vo.setWorldId(layout.getWorldId());
        vo.setViewType(layout.getViewType());
        vo.setScope(layout.getScope());
        vo.setUserId(layout.getUserId());
        vo.setPositions(layout.getPositions() == null ? new HashMap<>() : layout.getPositions());
        vo.setPinnedIds(layout.getPinnedIds() == null ? new ArrayList<>() : layout.getPinnedIds());
        vo.setVersion(layout.getVersion());
        vo.setUpdatedBy(layout.getUpdatedBy());
        vo.setUpdateTime(layout.getUpdateTime());
        return vo;
    }
}
