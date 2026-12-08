package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.TimelineShareRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.MapMarker;
import com.ocreate.entity.TimelineEra;
import com.ocreate.entity.TimelineEvent;
import com.ocreate.entity.TimelineShare;
import com.ocreate.entity.World;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.MapMarkerMapper;
import com.ocreate.mapper.TimelineEraMapper;
import com.ocreate.mapper.TimelineEventMapper;
import com.ocreate.mapper.TimelineShareMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.vo.PublicTimelineCharacterVO;
import com.ocreate.vo.PublicTimelineEraVO;
import com.ocreate.vo.PublicTimelineEventVO;
import com.ocreate.vo.PublicTimelineVO;
import com.ocreate.vo.TimelineShareVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimelineShareService {

    private final TimelineShareMapper timelineShareMapper;
    private final TimelineEventMapper timelineEventMapper;
    private final TimelineEraMapper timelineEraMapper;
    private final CharacterMapper characterMapper;
    private final MapMarkerMapper mapMarkerMapper;
    private final WorldMapper worldMapper;
    private final WorkspaceMapper workspaceMapper;
    private final WorldService worldService;

    public TimelineShareVO getSettings(Long userId, Long worldId) {
        World world = worldService.requireWorld(worldId, userId, false);
        TimelineShare share = timelineShareMapper.selectOne(Wrappers.<TimelineShare>lambdaQuery()
                .eq(TimelineShare::getWorldId, worldId)
                .last("LIMIT 1"));
        if (share == null) {
            TimelineShareVO vo = new TimelineShareVO();
            vo.setTitle(world.getName() + " · 编年史");
            vo.setSubtitle(world.getTagline());
            vo.setThemeColor("#7c3aed");
            vo.setShowDescriptions(true);
            vo.setShowCharacters(true);
            vo.setShowImages(true);
            vo.setShowTags(true);
            vo.setShowLocations(false);
            vo.setEnabled(false);
            vo.setViewCount(0);
            vo.setVersion(0);
            return vo;
        }
        return TimelineShareVO.from(share);
    }

    @Transactional(rollbackFor = Exception.class)
    public TimelineShareVO saveSettings(Long userId, Long worldId, TimelineShareRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        TimelineShare share = timelineShareMapper.selectOne(Wrappers.<TimelineShare>lambdaQuery()
                .eq(TimelineShare::getWorldId, worldId)
                .last("LIMIT 1"));
        if (share == null) {
            share = new TimelineShare();
            share.setWorldId(worldId);
            share.setWorkspaceId(world.getWorkspaceId());
            share.setUserId(userId);
            share.setSlug(generateSlug());
            share.setViewCount(0);
            share.setEnabled(0);
            share.setShowDescriptions(1);
            share.setShowCharacters(1);
            share.setShowImages(1);
            share.setShowTags(1);
            share.setShowLocations(0);
            apply(share, request, world);
            timelineShareMapper.insert(share);
        } else {
            if (request.getVersion() == null) {
                throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
            }
            share.setVersion(request.getVersion());
            apply(share, request, world);
            int rows = timelineShareMapper.updateById(share);
            if (rows == 0) {
                throw new BusinessException(409, "DATA_6001", "分享设置已被其他请求修改，请刷新后重试");
            }
        }
        return TimelineShareVO.from(timelineShareMapper.selectById(share.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public PublicTimelineVO publicGet(String slug) {
        TimelineShare share = timelineShareMapper.selectOne(Wrappers.<TimelineShare>lambdaQuery()
                .eq(TimelineShare::getSlug, slug)
                .eq(TimelineShare::getEnabled, 1)
                .last("LIMIT 1"));
        if (share == null) {
            throw new BusinessException(404, "SHARE_4001", "时间轴分享不存在或已关闭");
        }
        World world = worldMapper.selectById(share.getWorldId());
        if (world == null) {
            throw new BusinessException(404, "SHARE_4001", "世界观不存在");
        }
        Workspace workspace = workspaceMapper.selectById(share.getWorkspaceId());
        boolean watermark = workspace == null || !"LIFETIME".equals(workspace.getPlanCode());

        timelineShareMapper.incrementView(share.getId());

        List<TimelineEra> eras = timelineEraMapper.selectList(Wrappers.<TimelineEra>lambdaQuery()
                .eq(TimelineEra::getWorldId, world.getId())
                .orderByAsc(TimelineEra::getStartYear)
                .orderByAsc(TimelineEra::getSortOrder)
                .orderByAsc(TimelineEra::getId));
        List<TimelineEvent> events = timelineEventMapper.selectList(Wrappers.<TimelineEvent>lambdaQuery()
                .eq(TimelineEvent::getWorldId, world.getId())
                .orderByAsc(TimelineEvent::getCalendarYear)
                .orderByAsc(TimelineEvent::getSortOrder)
                .orderByAsc(TimelineEvent::getId));
        Map<Long, Character> characterMap = characterMapper.selectList(Wrappers.<Character>lambdaQuery()
                        .eq(Character::getWorldId, world.getId()))
                .stream()
                .collect(Collectors.toMap(Character::getId, Function.identity()));
        Map<Long, String> markerNames = mapMarkerMapper.selectList(Wrappers.<MapMarker>lambdaQuery()
                        .eq(MapMarker::getWorldId, world.getId()))
                .stream()
                .collect(Collectors.toMap(MapMarker::getId, MapMarker::getName, (a, b) -> a));

        PublicTimelineVO vo = new PublicTimelineVO();
        vo.setWorldName(world.getName());
        vo.setWorldTagline(world.getTagline());
        vo.setEra(world.getEra());
        vo.setCalendarName(world.getCalendarName());
        vo.setTitle(StringUtils.hasText(share.getTitle()) ? share.getTitle() : world.getName() + " · 编年史");
        vo.setSubtitle(StringUtils.hasText(share.getSubtitle()) ? share.getSubtitle() : world.getTagline());
        vo.setThemeColor(StringUtils.hasText(share.getThemeColor()) ? share.getThemeColor() : "#7c3aed");
        vo.setSlug(share.getSlug());
        vo.setViewCount((share.getViewCount() == null ? 0 : share.getViewCount()) + 1);
        vo.setWatermark(watermark);
        vo.setEras(eras.stream().map(this::toPublicEra).toList());
        vo.setEvents(events.stream().map(event -> toPublicEvent(event, share, characterMap, markerNames)).toList());
        return vo;
    }

    private PublicTimelineEraVO toPublicEra(TimelineEra era) {
        PublicTimelineEraVO vo = new PublicTimelineEraVO();
        vo.setId(era.getId());
        vo.setName(era.getName());
        vo.setStartYear(era.getStartYear());
        vo.setEndYear(era.getEndYear());
        vo.setColor(era.getColor());
        vo.setDescription(era.getDescription());
        return vo;
    }

    private PublicTimelineEventVO toPublicEvent(TimelineEvent event, TimelineShare share,
                                                Map<Long, Character> characterMap,
                                                Map<Long, String> markerNames) {
        PublicTimelineEventVO vo = new PublicTimelineEventVO();
        vo.setId(event.getId());
        vo.setCalendarYear(event.getCalendarYear());
        vo.setDisplayDate(event.getDisplayDate());
        vo.setEventType(event.getEventType());
        vo.setImportance(event.getImportance());
        vo.setEraId(event.getEraId());
        vo.setTitle(event.getTitle());
        if (flag(share.getShowDescriptions())) {
            vo.setDescription(event.getDescription());
        }
        if (flag(share.getShowImages())) {
            vo.setImageUrl(event.getImageUrl());
        }
        if (flag(share.getShowTags())) {
            vo.setTags(event.getTags());
        }
        if (flag(share.getShowCharacters()) && event.getCharacterIds() != null) {
            vo.setCharacters(event.getCharacterIds().stream()
                    .map(characterMap::get)
                    .filter(java.util.Objects::nonNull)
                    .map(this::toPublicCharacter)
                    .toList());
        }
        if (flag(share.getShowLocations()) && event.getLocationMarkerId() != null) {
            vo.setLocationName(markerNames.get(event.getLocationMarkerId()));
        }
        return vo;
    }

    private PublicTimelineCharacterVO toPublicCharacter(Character character) {
        PublicTimelineCharacterVO vo = new PublicTimelineCharacterVO();
        vo.setId(character.getId());
        vo.setName(character.getName());
        vo.setAvatarUrl(character.getAvatarUrl());
        vo.setIdentity(character.getIdentity());
        return vo;
    }

    private void apply(TimelineShare share, TimelineShareRequest request, World world) {
        share.setTitle(StringUtils.hasText(request.getTitle()) ? request.getTitle().trim() : world.getName() + " · 编年史");
        share.setSubtitle(StringUtils.hasText(request.getSubtitle()) ? request.getSubtitle().trim() : world.getTagline());
        if (StringUtils.hasText(request.getThemeColor())) {
            share.setThemeColor(request.getThemeColor());
        }
        share.setShowDescriptions(flagValue(request.getShowDescriptions(), share.getShowDescriptions()));
        share.setShowCharacters(flagValue(request.getShowCharacters(), share.getShowCharacters()));
        share.setShowImages(flagValue(request.getShowImages(), share.getShowImages()));
        share.setShowTags(flagValue(request.getShowTags(), share.getShowTags()));
        share.setShowLocations(flagValue(request.getShowLocations(), share.getShowLocations()));
        share.setEnabled(flagValue(request.getEnabled(), share.getEnabled()));
    }

    private int flagValue(Boolean value, Integer fallback) {
        if (value != null) {
            return value ? 1 : 0;
        }
        return fallback == null ? 0 : fallback;
    }

    private boolean flag(Integer value) {
        return value != null && value == 1;
    }

    private String generateSlug() {
        for (int i = 0; i < 10; i++) {
            String slug = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            Long count = timelineShareMapper.selectCount(Wrappers.<TimelineShare>lambdaQuery()
                    .eq(TimelineShare::getSlug, slug));
            if (count == null || count == 0) {
                return slug;
            }
        }
        throw new BusinessException(500, "SHARE_4002", "生成时间轴分享链接失败，请重试");
    }
}
