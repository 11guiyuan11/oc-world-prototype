package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.TimelineEraRequest;
import com.ocreate.dto.TimelineEventRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.CodexEntry;
import com.ocreate.entity.MapMarker;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.TimelineEra;
import com.ocreate.entity.TimelineEvent;
import com.ocreate.entity.TimelineHistory;
import com.ocreate.entity.World;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.CodexEntryMapper;
import com.ocreate.mapper.MapMarkerMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.TimelineEraMapper;
import com.ocreate.mapper.TimelineEventMapper;
import com.ocreate.mapper.TimelineHistoryMapper;
import com.ocreate.vo.TimelineEraVO;
import com.ocreate.vo.TimelineEventVO;
import com.ocreate.vo.TimelineHistoryVO;
import com.ocreate.websocket.TimelineSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimelineService {

    private static final Set<String> EVENT_TYPES = Set.of(
            "POLITICS", "WAR", "DISASTER", "CHARACTER", "MYSTERY", "DAILY", "OTHER");

    private final TimelineEventMapper timelineEventMapper;
    private final TimelineEraMapper timelineEraMapper;
    private final TimelineHistoryMapper timelineHistoryMapper;
    private final CharacterMapper characterMapper;
    private final CodexEntryMapper codexEntryMapper;
    private final MapMarkerMapper mapMarkerMapper;
    private final SysUserMapper sysUserMapper;
    private final ObjectMapper objectMapper;
    private final WorldService worldService;
    private final TimelineSocketHandler timelineSocketHandler;

    public List<TimelineEventVO> list(Long userId, Long worldId, String keyword, Long characterId,
                                      String eventType, Long eraId, Integer fromYear, Integer toYear,
                                      Boolean hasImage) {
        worldService.requireWorld(worldId, userId, false);
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim().toLowerCase(Locale.ROOT) : null;
        String normalizedType = StringUtils.hasText(eventType) ? eventType.trim().toUpperCase(Locale.ROOT) : null;
        List<TimelineEvent> events = timelineEventMapper.selectList(Wrappers.<TimelineEvent>lambdaQuery()
                .eq(TimelineEvent::getWorldId, worldId)
                .orderByAsc(TimelineEvent::getCalendarYear)
                .orderByAsc(TimelineEvent::getSortOrder)
                .orderByAsc(TimelineEvent::getId));
        return events.stream()
                .filter(event -> normalizedKeyword == null || matchesKeyword(event, normalizedKeyword))
                .filter(event -> characterId == null || (event.getCharacterIds() != null
                        && event.getCharacterIds().contains(characterId)))
                .filter(event -> normalizedType == null || normalizedType.equalsIgnoreCase(event.getEventType()))
                .filter(event -> eraId == null || eraId.equals(event.getEraId()))
                .filter(event -> fromYear == null || event.getCalendarYear() >= fromYear)
                .filter(event -> toYear == null || event.getCalendarYear() <= toYear)
                .filter(event -> !Boolean.TRUE.equals(hasImage)
                        || StringUtils.hasText(event.getImageUrl()))
                .map(TimelineEventVO::from)
                .toList();
    }

    public TimelineEventVO get(Long userId, Long eventId) {
        TimelineEvent event = requireEvent(eventId, userId, false);
        return TimelineEventVO.from(event);
    }

    @Transactional(rollbackFor = Exception.class)
    public TimelineEventVO create(Long userId, Long worldId, TimelineEventRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        validateEventRequest(worldId, request, null);
        TimelineEvent event = new TimelineEvent();
        event.setWorldId(worldId);
        event.setWorkspaceId(world.getWorkspaceId());
        event.setUserId(userId);
        apply(event, request);
        timelineEventMapper.insert(event);
        TimelineEvent saved = timelineEventMapper.selectById(event.getId());
        saveHistory(saved, userId);
        timelineSocketHandler.broadcast(worldId, saved.getId(), "created", userId);
        return TimelineEventVO.from(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public TimelineEventVO update(Long userId, Long eventId, TimelineEventRequest request) {
        TimelineEvent event = requireEvent(eventId, userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        validateEventRequest(event.getWorldId(), request, eventId);
        event.setVersion(request.getVersion());
        apply(event, request);
        int rows = timelineEventMapper.updateById(event);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "事件已被其他请求修改，请刷新后重试");
        }
        TimelineEvent saved = timelineEventMapper.selectById(eventId);
        saveHistory(saved, userId);
        timelineSocketHandler.broadcast(saved.getWorldId(), saved.getId(), "updated", userId);
        return TimelineEventVO.from(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long eventId) {
        TimelineEvent event = requireEvent(eventId, userId, true);
        timelineEventMapper.deleteById(eventId);
        timelineSocketHandler.broadcast(event.getWorldId(), eventId, "deleted", userId);
    }

    public List<TimelineEraVO> listEras(Long userId, Long worldId) {
        worldService.requireWorld(worldId, userId, false);
        return timelineEraMapper.selectList(Wrappers.<TimelineEra>lambdaQuery()
                        .eq(TimelineEra::getWorldId, worldId)
                        .orderByAsc(TimelineEra::getStartYear)
                        .orderByAsc(TimelineEra::getSortOrder)
                        .orderByAsc(TimelineEra::getId))
                .stream()
                .map(TimelineEraVO::from)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public TimelineEraVO createEra(Long userId, Long worldId, TimelineEraRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        validateEraRequest(request);
        TimelineEra era = new TimelineEra();
        era.setWorldId(worldId);
        era.setWorkspaceId(world.getWorkspaceId());
        era.setUserId(userId);
        applyEra(era, request);
        timelineEraMapper.insert(era);
        timelineSocketHandler.broadcast(worldId, null, "era-changed", userId);
        return TimelineEraVO.from(timelineEraMapper.selectById(era.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public TimelineEraVO updateEra(Long userId, Long eraId, TimelineEraRequest request) {
        TimelineEra era = timelineEraMapper.selectById(eraId);
        if (era == null) {
            throw new BusinessException(404, "DATA_6003", "纪元不存在");
        }
        worldService.requireWorld(era.getWorldId(), userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        validateEraRequest(request);
        era.setVersion(request.getVersion());
        applyEra(era, request);
        int rows = timelineEraMapper.updateById(era);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "纪元已被其他请求修改，请刷新后重试");
        }
        timelineSocketHandler.broadcast(era.getWorldId(), null, "era-changed", userId);
        return TimelineEraVO.from(timelineEraMapper.selectById(eraId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteEra(Long userId, Long eraId) {
        TimelineEra era = timelineEraMapper.selectById(eraId);
        if (era == null) {
            throw new BusinessException(404, "DATA_6003", "纪元不存在");
        }
        worldService.requireWorld(era.getWorldId(), userId, true);
        timelineEraMapper.deleteById(eraId);
        timelineEventMapper.update(null, Wrappers.<TimelineEvent>lambdaUpdate()
                .eq(TimelineEvent::getWorldId, era.getWorldId())
                .eq(TimelineEvent::getEraId, eraId)
                .set(TimelineEvent::getEraId, null));
        timelineSocketHandler.broadcast(era.getWorldId(), null, "era-deleted", userId);
    }

    public List<TimelineHistoryVO> listHistory(Long userId, Long eventId) {
        TimelineEvent event = requireEvent(eventId, userId, false);
        List<TimelineHistory> rows = timelineHistoryMapper.selectList(Wrappers.<TimelineHistory>lambdaQuery()
                .eq(TimelineHistory::getEventId, eventId)
                .orderByDesc(TimelineHistory::getId)
                .last("LIMIT 40"));
        if (rows.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = rows.stream().map(TimelineHistory::getCreatedBy)
                .filter(java.util.Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, String> names = sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getNickname, (a, b) -> a));
        return rows.stream().map(row -> {
            TimelineHistoryVO vo = TimelineHistoryVO.from(row);
            vo.setCreatedByName(names.getOrDefault(row.getCreatedBy(), "成员"));
            return vo;
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public TimelineEventVO restoreHistory(Long userId, Long eventId, Long historyId) {
        TimelineEvent event = requireEvent(eventId, userId, true);
        TimelineHistory history = timelineHistoryMapper.selectById(historyId);
        if (history == null || !eventId.equals(history.getEventId())) {
            throw new BusinessException(404, "DATA_6004", "历史版本不存在");
        }
        Object node = history.getSnapshot() == null ? null : history.getSnapshot().get("event");
        if (node == null) {
            throw new BusinessException(400, "DATA_6004", "历史版本内容为空");
        }
        TimelineEventVO snapshot = objectMapper.convertValue(node, TimelineEventVO.class);
        snapshot.setUpdateTime(null);
        int currentVersion = event.getVersion() == null ? 0 : event.getVersion();
        event.setVersion(currentVersion);
        applySnapshot(event, snapshot);
        int rows = timelineEventMapper.updateById(event);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "事件已被其他请求修改，请刷新后重试");
        }
        TimelineEvent saved = timelineEventMapper.selectById(eventId);
        saveHistory(saved, userId);
        timelineSocketHandler.broadcast(saved.getWorldId(), saved.getId(), "restored", userId);
        return TimelineEventVO.from(saved);
    }

    public TimelineEvent requireEvent(Long eventId, Long userId, boolean write) {
        TimelineEvent event = timelineEventMapper.selectById(eventId);
        if (event == null) {
            throw new BusinessException(404, "DATA_6002", "时间轴事件不存在");
        }
        worldService.requireWorld(event.getWorldId(), userId, write);
        return event;
    }

    private boolean matchesKeyword(TimelineEvent event, String keyword) {
        if (contains(event.getTitle(), keyword) || contains(event.getDescription(), keyword)) {
            return true;
        }
        if (event.getTags() != null) {
            for (String tag : event.getTags()) {
                if (contains(tag, keyword)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private void validateEventRequest(Long worldId, TimelineEventRequest request, Long currentEventId) {
        String type = normalizeType(request.getEventType());
        if (!EVENT_TYPES.contains(type)) {
            throw new BusinessException(400, "DATA_6005", "事件类型不合法");
        }
        if (request.getEraId() != null) {
            TimelineEra era = timelineEraMapper.selectById(request.getEraId());
            if (era == null || !worldId.equals(era.getWorldId())) {
                throw new BusinessException(400, "DATA_6006", "所属纪元不属于当前世界");
            }
        }
        if (request.getCharacterIds() != null && !request.getCharacterIds().isEmpty()) {
            List<Character> characters = characterMapper.selectBatchIds(request.getCharacterIds());
            if (characters.size() != new LinkedHashSet<>(request.getCharacterIds()).size()
                    || characters.stream().anyMatch(character -> !worldId.equals(character.getWorldId()))) {
                throw new BusinessException(400, "DATA_6007", "关联角色不属于当前世界");
            }
        }
        if (request.getCodexId() != null) {
            CodexEntry entry = codexEntryMapper.selectById(request.getCodexId());
            if (entry == null || !worldId.equals(entry.getWorldId())) {
                throw new BusinessException(400, "DATA_6008", "关联图鉴不属于当前世界");
            }
        }
        if (request.getLocationMarkerId() != null) {
            MapMarker marker = mapMarkerMapper.selectById(request.getLocationMarkerId());
            if (marker == null || !worldId.equals(marker.getWorldId())) {
                throw new BusinessException(400, "DATA_6009", "关联地点不属于当前世界");
            }
        }
        if (request.getRelatedEventIds() != null && !request.getRelatedEventIds().isEmpty()) {
            List<Long> ids = new ArrayList<>(new LinkedHashSet<>(request.getRelatedEventIds()));
            if (currentEventId != null) {
                ids.remove(currentEventId);
            }
            if (!ids.isEmpty()) {
                List<TimelineEvent> related = timelineEventMapper.selectBatchIds(ids);
                if (related.size() != ids.size()
                        || related.stream().anyMatch(event -> !worldId.equals(event.getWorldId()))) {
                    throw new BusinessException(400, "DATA_6010", "关联事件不属于当前世界");
                }
            }
        }
    }

    private void validateEraRequest(TimelineEraRequest request) {
        if (request.getStartYear() > request.getEndYear()) {
            throw new BusinessException(400, "DATA_6011", "纪元起始年份不能晚于结束年份");
        }
    }

    private void apply(TimelineEvent event, TimelineEventRequest request) {
        event.setCalendarYear(request.getCalendarYear());
        event.setDisplayDate(request.getDisplayDate());
        event.setEventType(normalizeType(request.getEventType()));
        event.setImportance(request.getImportance() == null ? 0 : request.getImportance());
        event.setEraId(request.getEraId());
        event.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        event.setTitle(request.getTitle().trim());
        event.setDescription(request.getDescription());
        event.setCharacterIds(request.getCharacterIds());
        event.setTags(normalizeTags(request.getTags()));
        event.setImageUrl(request.getImageUrl());
        event.setLocationMarkerId(request.getLocationMarkerId());
        event.setCodexId(request.getCodexId());
        event.setRelatedEventIds(normalizeRelatedIds(request.getRelatedEventIds()));
    }

    private void applySnapshot(TimelineEvent event, TimelineEventVO snapshot) {
        event.setCalendarYear(snapshot.getCalendarYear());
        event.setDisplayDate(snapshot.getDisplayDate());
        event.setEventType(normalizeType(snapshot.getEventType()));
        event.setImportance(snapshot.getImportance() == null ? 0 : snapshot.getImportance());
        event.setEraId(snapshot.getEraId());
        event.setSortOrder(snapshot.getSortOrder() == null ? 0 : snapshot.getSortOrder());
        event.setTitle(snapshot.getTitle());
        event.setDescription(snapshot.getDescription());
        event.setCharacterIds(snapshot.getCharacterIds());
        event.setTags(snapshot.getTags());
        event.setImageUrl(snapshot.getImageUrl());
        event.setLocationMarkerId(snapshot.getLocationMarkerId());
        event.setCodexId(snapshot.getCodexId());
        event.setRelatedEventIds(snapshot.getRelatedEventIds());
    }

    private void applyEra(TimelineEra era, TimelineEraRequest request) {
        era.setName(request.getName().trim());
        era.setStartYear(request.getStartYear());
        era.setEndYear(request.getEndYear());
        era.setColor(StringUtils.hasText(request.getColor()) ? request.getColor() : "#7c3aed");
        era.setDescription(request.getDescription());
        era.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    private void saveHistory(TimelineEvent event, Long userId) {
        if (event == null) {
            return;
        }
        TimelineEventVO snapshotVO = TimelineEventVO.from(event);
        snapshotVO.setUpdateTime(null);
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("event", snapshotVO);
        TimelineHistory history = new TimelineHistory();
        history.setWorldId(event.getWorldId());
        history.setEventId(event.getId());
        history.setSnapshot(snapshot);
        history.setVersion(event.getVersion() == null ? 0 : event.getVersion());
        history.setCreatedBy(userId);
        timelineHistoryMapper.insert(history);
    }

    private String normalizeType(String type) {
        if (!StringUtils.hasText(type)) {
            return "OTHER";
        }
        return type.trim().toUpperCase(Locale.ROOT);
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return null;
        }
        List<String> cleaned = tags.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .limit(12)
                .toList();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private List<Long> normalizeRelatedIds(List<Long> ids) {
        if (ids == null) {
            return null;
        }
        List<Long> cleaned = new ArrayList<>(new LinkedHashSet<>(ids.stream().filter(java.util.Objects::nonNull).toList()));
        return cleaned.isEmpty() ? null : cleaned;
    }
}
