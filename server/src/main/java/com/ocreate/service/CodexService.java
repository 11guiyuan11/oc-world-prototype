package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.CodexRequest;
import com.ocreate.entity.CodexEntry;
import com.ocreate.entity.World;
import com.ocreate.mapper.CodexEntryMapper;
import com.ocreate.vo.CodexEntryVO;
import com.ocreate.vo.CodexFacetVO;
import com.ocreate.vo.CodexFacetsVO;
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
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CodexService {

    private static final Set<String> CATEGORIES = Set.of("角色", "地点", "组织", "物品", "种族", "术语");
    private static final List<String> CATEGORY_ORDER = List.of("角色", "地点", "组织", "物品", "种族", "术语");

    private final CodexEntryMapper codexEntryMapper;
    private final WorldService worldService;

    public List<CodexEntryVO> list(Long userId, Long worldId, String category, String keyword,
                                   String tag, String sort) {
        worldService.requireWorld(worldId, userId, false);
        String normalizedKeyword = StringUtils.hasText(keyword)
                ? keyword.trim().toLowerCase(Locale.ROOT) : null;
        List<CodexEntry> entries = codexEntryMapper.selectList(Wrappers.<CodexEntry>lambdaQuery()
                .eq(CodexEntry::getWorldId, worldId));
        return entries.stream()
                .filter(entry -> !StringUtils.hasText(category) || category.equals(entry.getCategory()))
                .filter(entry -> !StringUtils.hasText(tag)
                        || (entry.getTags() != null && entry.getTags().contains(tag)))
                .filter(entry -> normalizedKeyword == null || matches(entry, normalizedKeyword))
                .sorted(comparator(sort))
                .map(CodexEntryVO::from)
                .toList();
    }

    public CodexFacetsVO facets(Long userId, Long worldId) {
        worldService.requireWorld(worldId, userId, false);
        List<CodexEntry> entries = codexEntryMapper.selectList(Wrappers.<CodexEntry>lambdaQuery()
                .eq(CodexEntry::getWorldId, worldId));
        Map<String, Integer> categoryMap = new LinkedHashMap<>();
        for (String category : CATEGORY_ORDER) {
            categoryMap.put(category, 0);
        }
        Map<String, Integer> tagMap = new LinkedHashMap<>();
        int pinned = 0;
        int cover = 0;
        for (CodexEntry entry : entries) {
            categoryMap.merge(entry.getCategory(), 1, Integer::sum);
            if (entry.getPinned() != null && entry.getPinned() == 1) {
                pinned++;
            }
            if (StringUtils.hasText(entry.getCoverUrl())) {
                cover++;
            }
            if (entry.getTags() != null) {
                for (String entryTag : entry.getTags()) {
                    if (StringUtils.hasText(entryTag)) {
                        tagMap.merge(entryTag, 1, Integer::sum);
                    }
                }
            }
        }
        CodexFacetsVO vo = new CodexFacetsVO();
        vo.setTotal(entries.size());
        vo.setPinned(pinned);
        vo.setWithCover(cover);
        List<CodexFacetVO> categories = new ArrayList<>();
        categoryMap.forEach((name, count) -> categories.add(new CodexFacetVO(name, count)));
        vo.setCategories(categories);
        List<CodexFacetVO> tags = new ArrayList<>();
        tagMap.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> tags.add(new CodexFacetVO(entry.getKey(), entry.getValue())));
        vo.setTags(tags);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public CodexEntryVO create(Long userId, Long worldId, CodexRequest request) {
        World world = worldService.requireWorld(worldId, userId, true);
        validateCategory(request.getCategory());
        CodexEntry entry = new CodexEntry();
        entry.setWorldId(worldId);
        entry.setWorkspaceId(world.getWorkspaceId());
        entry.setUserId(userId);
        apply(entry, request);
        codexEntryMapper.insert(entry);
        return CodexEntryVO.from(codexEntryMapper.selectById(entry.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public CodexEntryVO update(Long userId, Long entryId, CodexRequest request) {
        CodexEntry entry = requireEntry(entryId, userId, true);
        if (request.getVersion() == null) {
            throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
        }
        validateCategory(request.getCategory());
        entry.setVersion(request.getVersion());
        apply(entry, request);
        int rows = codexEntryMapper.updateById(entry);
        if (rows == 0) {
            throw new BusinessException(409, "DATA_6001", "图鉴条目已被其他请求修改，请刷新后重试");
        }
        return CodexEntryVO.from(codexEntryMapper.selectById(entryId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long entryId) {
        requireEntry(entryId, userId, true);
        codexEntryMapper.deleteById(entryId);
    }

    public CodexEntry requireEntry(Long entryId, Long userId, boolean write) {
        CodexEntry entry = codexEntryMapper.selectById(entryId);
        if (entry == null) {
            throw new BusinessException(404, "DATA_6002", "图鉴条目不存在");
        }
        worldService.requireWorld(entry.getWorldId(), userId, write);
        return entry;
    }

    private void validateCategory(String category) {
        if (!CATEGORIES.contains(category)) {
            throw new BusinessException(400, "CODEX_4001", "图鉴分类不合法");
        }
    }

    private boolean matches(CodexEntry entry, String keyword) {
        if (contains(entry.getTitle(), keyword) || contains(entry.getSummary(), keyword)
                || contains(entry.getContent(), keyword)) {
            return true;
        }
        return entry.getTags() != null
                && entry.getTags().stream().anyMatch(tag -> contains(tag, keyword));
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private Comparator<CodexEntry> comparator(String sort) {
        Comparator<CodexEntry> pinnedFirst = Comparator.comparing(
                entry -> entry.getPinned() != null && entry.getPinned() == 1 ? 0 : 1);
        Comparator<CodexEntry> updated = Comparator.comparing(
                CodexEntry::getUpdateTime,
                Comparator.nullsLast(Comparator.reverseOrder()));
        String normalized = StringUtils.hasText(sort) ? sort.trim().toLowerCase(Locale.ROOT) : "pinned";
        return switch (normalized) {
            case "name" -> Comparator.comparing(CodexEntry::getTitle, Comparator.nullsLast(String::compareTo));
            case "created" -> Comparator.comparing(
                    CodexEntry::getCreateTime,
                    Comparator.nullsLast(Comparator.reverseOrder()));
            case "updated" -> updated;
            default -> pinnedFirst.thenComparing(updated);
        };
    }

    private void apply(CodexEntry entry, CodexRequest request) {
        entry.setCategory(request.getCategory());
        entry.setTitle(request.getTitle().trim());
        entry.setSummary(normalizeSummary(request.getSummary(), request.getContent()));
        entry.setCoverUrl(request.getCoverUrl());
        entry.setContent(request.getContent());
        entry.setTags(request.getTags());
        if (request.getPinned() != null) {
            entry.setPinned(request.getPinned() ? 1 : 0);
        }
    }

    private String normalizeSummary(String summary, String content) {
        if (StringUtils.hasText(summary)) {
            return summary.trim();
        }
        if (!StringUtils.hasText(content)) {
            return "";
        }
        String text = content.replaceAll("\\s+", " ").trim();
        return text.length() <= 150 ? text : text.substring(0, 150) + "…";
    }
}
