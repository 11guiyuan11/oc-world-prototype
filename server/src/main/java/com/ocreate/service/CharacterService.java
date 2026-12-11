package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.dto.CharacterRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.Relation;
import com.ocreate.entity.TimelineEvent;
import com.ocreate.entity.World;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.RelationMapper;
import com.ocreate.mapper.TimelineEventMapper;
import com.ocreate.vo.CharacterFacetVO;
import com.ocreate.vo.CharacterFacetsVO;
import com.ocreate.vo.CharacterProfileVO;
import com.ocreate.vo.CharacterRelationVO;
import com.ocreate.vo.CharacterVO;
import com.ocreate.vo.TimelineEventVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final CharacterMapper characterMapper;
    private final RelationMapper relationMapper;
    private final TimelineEventMapper timelineEventMapper;
    private final WorldService worldService;
    private final WorkspaceService workspaceService;
    private final CascadeDeleteService cascadeDeleteService;

    public PageResult<CharacterVO> page(Long userId, Long worldId, String keyword, String faction,
                                        String tag, Boolean hasAvatar, Boolean pinned, String sort,
                                        long current, long size) {
        worldService.requireWorld(worldId, userId, false);
        List<Character> all = characterMapper.selectList(Wrappers.<Character>lambdaQuery()
                .eq(Character::getWorldId, worldId));
        Map<Long, Integer> relationCounts = relationCounts(worldId);
        Map<Long, Integer> eventCounts = eventCounts(worldId);

        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim().toLowerCase(Locale.ROOT) : null;
        List<Character> filtered = all.stream()
                .filter(character -> normalizedKeyword == null || matches(character, normalizedKeyword))
                .filter(character -> !StringUtils.hasText(faction) || faction.equals(character.getFaction()))
                .filter(character -> !StringUtils.hasText(tag)
                        || (character.getPersonalityTags() != null && character.getPersonalityTags().contains(tag)))
                .filter(character -> !Boolean.TRUE.equals(hasAvatar) || StringUtils.hasText(character.getAvatarUrl()))
                .filter(character -> !Boolean.TRUE.equals(pinned)
                        || (character.getPinned() != null && character.getPinned() == 1))
                .sorted(characterComparator(sort))
                .toList();

        int pageSize = (int) Math.min(Math.max(size, 1), 100);
        int pageCurrent = (int) Math.max(current, 1);
        int from = Math.min((pageCurrent - 1) * pageSize, filtered.size());
        int to = Math.min(from + pageSize, filtered.size());
        List<CharacterVO> records = filtered.subList(from, to).stream()
                .map(character -> toVO(character, relationCounts, eventCounts))
                .toList();
        return new PageResult<>(records, filtered.size(), pageCurrent, pageSize);
    }

    public CharacterFacetsVO facets(Long userId, Long worldId) {
        worldService.requireWorld(worldId, userId, false);
        List<Character> all = characterMapper.selectList(Wrappers.<Character>lambdaQuery()
                .eq(Character::getWorldId, worldId));
        Map<String, Integer> factionMap = new LinkedHashMap<>();
        Map<String, Integer> tagMap = new LinkedHashMap<>();
        int pinnedCount = 0;
        int avatarCount = 0;
        for (Character character : all) {
            if (character.getPinned() != null && character.getPinned() == 1) {
                pinnedCount++;
            }
            if (StringUtils.hasText(character.getAvatarUrl())) {
                avatarCount++;
            }
            if (StringUtils.hasText(character.getFaction())) {
                factionMap.merge(character.getFaction(), 1, Integer::sum);
            }
            if (character.getPersonalityTags() != null) {
                for (String tag : character.getPersonalityTags()) {
                    if (StringUtils.hasText(tag)) {
                        tagMap.merge(tag, 1, Integer::sum);
                    }
                }
            }
        }
        CharacterFacetsVO vo = new CharacterFacetsVO();
        vo.setTotal(all.size());
        vo.setPinned(pinnedCount);
        vo.setWithAvatar(avatarCount);
        vo.setFactions(toFacets(factionMap));
        vo.setTags(toFacets(tagMap));
        return vo;
    }

    public CharacterProfileVO profile(Long userId, Long characterId) {
        Character character = requireCharacter(characterId, userId, false);
        Map<Long, Integer> relationCounts = relationCounts(character.getWorldId());
        Map<Long, Integer> eventCounts = eventCounts(character.getWorldId());
        CharacterProfileVO vo = new CharacterProfileVO();
        vo.setCharacter(toVO(character, relationCounts, eventCounts));

        List<Relation> relations = relationMapper.selectList(Wrappers.<Relation>lambdaQuery()
                .eq(Relation::getWorldId, character.getWorldId())
                .and(w -> w.eq(Relation::getSourceId, characterId)
                        .or()
                        .eq(Relation::getTargetId, characterId))
                .orderByAsc(Relation::getId));
        Map<Long, Character> characterMap = characterMapper.selectList(Wrappers.<Character>lambdaQuery()
                        .eq(Character::getWorldId, character.getWorldId()))
                .stream().collect(Collectors.toMap(Character::getId, item -> item));
        vo.setRelations(relations.stream().map(relation -> {
            boolean outgoing = characterId.equals(relation.getSourceId());
            Long otherId = outgoing ? relation.getTargetId() : relation.getSourceId();
            Character other = characterMap.get(otherId);
            CharacterRelationVO item = new CharacterRelationVO();
            item.setId(relation.getId());
            item.setOtherId(otherId);
            item.setOtherName(other == null ? "未知角色" : other.getName());
            item.setOtherAvatarUrl(other == null ? null : other.getAvatarUrl());
            item.setType(relation.getType());
            item.setLabel(relation.getLabel());
            item.setColor(relation.getColor());
            item.setNote(relation.getNote());
            item.setDirection(outgoing ? "OUT" : "IN");
            return item;
        }).toList());

        List<TimelineEvent> events = timelineEventMapper.selectList(Wrappers.<TimelineEvent>lambdaQuery()
                .eq(TimelineEvent::getWorldId, character.getWorldId())
                .orderByAsc(TimelineEvent::getCalendarYear)
                .orderByAsc(TimelineEvent::getSortOrder)
                .orderByAsc(TimelineEvent::getId));
        vo.setEvents(events.stream()
                .filter(event -> event.getCharacterIds() != null && event.getCharacterIds().contains(characterId))
                .map(TimelineEventVO::from)
                .toList());
        return vo;
    }

    public CharacterVO get(Long userId, Long characterId) {
        Character character = requireCharacter(characterId, userId, false);
        return toVO(character, relationCounts(character.getWorldId()), eventCounts(character.getWorldId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public CharacterVO create(Long userId, Long worldId, CharacterRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        Workspace workspace = workspaceService.requireWorkspace(world.getWorkspaceId(), userId, true);
        workspaceService.checkCharacterQuota(workspace, worldId);

        Character character = new Character();
        character.setWorldId(worldId);
        character.setWorkspaceId(world.getWorkspaceId());
        character.setUserId(userId);
        apply(character, request);
        characterMapper.insert(character);
        return toVO(characterMapper.selectById(character.getId()), relationCounts(worldId), eventCounts(worldId));
    }

    @Transactional(rollbackFor = Exception.class)
    public CharacterVO update(Long userId, Long characterId, CharacterRequest request) {
        Character character = requireCharacter(characterId, userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        character.setVersion(request.getVersion());
        apply(character, request);
        int rows = characterMapper.updateById(character);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "角色已被其他请求修改，请刷新后重试");
        }
        Character saved = characterMapper.selectById(characterId);
        return toVO(saved, relationCounts(saved.getWorldId()), eventCounts(saved.getWorldId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long characterId) {
        Character character = requireCharacter(characterId, userId, true);
        cascadeDeleteService.deleteCharacter(characterId, character.getWorldId(), character.getWorkspaceId());
    }

    public Character requireCharacter(Long characterId, Long userId, boolean write) {
        Character character = characterMapper.selectById(characterId);
        if (character == null) {
            throw new BusinessException(404, "DATA_6002", "角色不存在");
        }
        worldService.requireWorld(character.getWorldId(), userId, write);
        return character;
    }

    private CharacterVO toVO(Character character, Map<Long, Integer> relationCounts, Map<Long, Integer> eventCounts) {
        CharacterVO vo = CharacterVO.from(character);
        vo.setRelationCount(relationCounts.getOrDefault(character.getId(), 0));
        vo.setEventCount(eventCounts.getOrDefault(character.getId(), 0));
        return vo;
    }

    private Map<Long, Integer> relationCounts(Long worldId) {
        Map<Long, Integer> counts = new LinkedHashMap<>();
        for (Relation relation : relationMapper.selectList(Wrappers.<Relation>lambdaQuery()
                .eq(Relation::getWorldId, worldId))) {
            counts.merge(relation.getSourceId(), 1, Integer::sum);
            counts.merge(relation.getTargetId(), 1, Integer::sum);
        }
        return counts;
    }

    private Map<Long, Integer> eventCounts(Long worldId) {
        Map<Long, Integer> counts = new LinkedHashMap<>();
        for (TimelineEvent event : timelineEventMapper.selectList(Wrappers.<TimelineEvent>lambdaQuery()
                .eq(TimelineEvent::getWorldId, worldId))) {
            if (event.getCharacterIds() != null) {
                for (Long id : event.getCharacterIds()) {
                    counts.merge(id, 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    private List<CharacterFacetVO> toFacets(Map<String, Integer> counts) {
        List<CharacterFacetVO> result = new ArrayList<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> result.add(new CharacterFacetVO(entry.getKey(), entry.getValue())));
        return result;
    }

    private boolean matches(Character character, String keyword) {
        List<String> fields = new ArrayList<>();
        fields.add(character.getName());
        fields.add(character.getIdentity());
        fields.add(character.getFaction());
        if (character.getAliases() != null) {
            fields.addAll(character.getAliases());
        }
        return fields.stream().filter(StringUtils::hasText)
                .anyMatch(value -> value.toLowerCase(Locale.ROOT).contains(keyword));
    }

    private Comparator<Character> characterComparator(String sort) {
        Comparator<Character> pinnedFirst = Comparator.comparing(
                character -> character.getPinned() != null && character.getPinned() == 1 ? 0 : 1);
        Comparator<Character> updated = Comparator.comparing(
                Character::getUpdateTime,
                Comparator.nullsLast(Comparator.reverseOrder()));
        String normalized = StringUtils.hasText(sort) ? sort.trim().toLowerCase(Locale.ROOT) : "pinned";
        return switch (normalized) {
            case "name" -> Comparator.comparing(Character::getName, Comparator.nullsLast(String::compareTo));
            case "created" -> Comparator.comparing(
                    Character::getCreateTime,
                    Comparator.nullsLast(Comparator.reverseOrder()));
            case "updated" -> updated;
            default -> pinnedFirst.thenComparing(updated);
        };
    }

    private void apply(Character character, CharacterRequest request) {
        character.setName(request.getName().trim());
        character.setAliases(request.getAliases());
        character.setIdentity(request.getIdentity());
        character.setAge(request.getAge());
        character.setFaction(request.getFaction());
        character.setAvatarUrl(request.getAvatarUrl());
        character.setThemeColor(request.getThemeColor());
        character.setIntro(request.getIntro());
        character.setLongBio(request.getLongBio());
        character.setPersonalityTags(request.getPersonalityTags());
        character.setAppearance(request.getAppearance());
        character.setAttributes(request.getAttributes());
        character.setTaboos(request.getTaboos());
        if (request.getPinned() != null) {
            character.setPinned(request.getPinned() ? 1 : 0);
        }
    }
}
