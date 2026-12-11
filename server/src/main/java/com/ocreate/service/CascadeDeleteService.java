package com.ocreate.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 世界/角色删除时的关联数据与图片资源清理。
 *
 * <p>项目没有数据库外键，删除主实体时必须显式清理关联表；图片资源只在没有被
 * 其他世界、角色、用户资料引用时才物理删除，避免误删复用 URL。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CascadeDeleteService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final AssetService assetService;

    @Transactional(rollbackFor = Exception.class)
    public void deleteWorld(Long worldId, Long workspaceId) {
        Set<String> assetUrls = collectWorldAssetUrls(worldId);

        jdbcTemplate.update("DELETE FROM oc_relation_layout_history WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_relation_layout WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_timeline_history WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_map_history WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_map_route WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_map_shape WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_map_marker WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_map_node WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_share_card WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_timeline_share WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_relation WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_timeline_event WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_timeline_era WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_codex_entry WHERE world_id = ?", worldId);
        jdbcTemplate.update("DELETE FROM oc_character WHERE world_id = ?", worldId);
        jdbcTemplate.update("UPDATE oc_world SET deleted = 1 WHERE id = ?", worldId);

        cleanupAssets(workspaceId, assetUrls);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCharacter(Long characterId, Long worldId, Long workspaceId) {
        String avatarUrl = firstUrl("SELECT avatar_url FROM oc_character WHERE id = ?", characterId);

        jdbcTemplate.update(
                "DELETE FROM oc_relation WHERE world_id = ? AND (source_id = ? OR target_id = ?)",
                worldId, characterId, characterId);
        removeCharacterFromEvents(worldId, characterId);
        jdbcTemplate.update("UPDATE oc_map_marker SET character_id = NULL WHERE character_id = ?", characterId);
        jdbcTemplate.update("DELETE FROM oc_share_card WHERE character_id = ?", characterId);
        jdbcTemplate.update("DELETE FROM oc_character WHERE id = ?", characterId);

        Set<String> urls = new LinkedHashSet<>();
        if (StringUtils.hasText(avatarUrl)) {
            urls.add(avatarUrl);
        }
        cleanupAssets(workspaceId, urls);
    }

    private void removeCharacterFromEvents(Long worldId, Long characterId) {
        List<java.util.Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, character_ids FROM oc_timeline_event WHERE world_id = ? AND character_ids IS NOT NULL",
                worldId);
        for (var row : rows) {
            Object raw = row.get("character_ids");
            if (raw == null) {
                continue;
            }
            try {
                List<Long> ids = objectMapper.readValue(raw.toString(), new TypeReference<List<Long>>() {});
                if (!ids.remove(characterId)) {
                    continue;
                }
                Long eventId = ((Number) row.get("id")).longValue();
                if (ids.isEmpty()) {
                    jdbcTemplate.update("UPDATE oc_timeline_event SET character_ids = NULL WHERE id = ?", eventId);
                } else {
                    jdbcTemplate.update("UPDATE oc_timeline_event SET character_ids = ? WHERE id = ?",
                            objectMapper.writeValueAsString(ids), eventId);
                }
            } catch (Exception e) {
                log.warn("clean character from timeline event failed, event={}", row.get("id"), e);
            }
        }
    }

    private Set<String> collectWorldAssetUrls(Long worldId) {
        Set<String> urls = new LinkedHashSet<>();
        addUrls(urls, jdbcTemplate.queryForList(
                "SELECT cover_url FROM oc_world WHERE id = ?", String.class, worldId));
        addUrls(urls, jdbcTemplate.queryForList(
                "SELECT avatar_url FROM oc_character WHERE world_id = ?", String.class, worldId));
        addUrls(urls, jdbcTemplate.queryForList(
                "SELECT cover_url FROM oc_codex_entry WHERE world_id = ?", String.class, worldId));
        addUrls(urls, jdbcTemplate.queryForList(
                "SELECT image_url FROM oc_timeline_event WHERE world_id = ?", String.class, worldId));
        addUrls(urls, jdbcTemplate.queryForList(
                "SELECT image_url FROM oc_map_node WHERE world_id = ?", String.class, worldId));
        return urls;
    }

    private void cleanupAssets(Long workspaceId, Set<String> urls) {
        for (String url : urls) {
            if (!StringUtils.hasText(url) || !url.startsWith("/uploads/")) {
                continue;
            }
            if (!isReferenced(url)) {
                assetService.deleteByWorkspaceUrl(workspaceId, url);
            }
        }
    }

    private boolean isReferenced(String url) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT
                  (SELECT COUNT(*) FROM oc_world WHERE cover_url = ? AND deleted = 0)
                + (SELECT COUNT(*) FROM oc_character WHERE avatar_url = ? AND deleted = 0)
                + (SELECT COUNT(*) FROM oc_codex_entry WHERE cover_url = ? AND deleted = 0)
                + (SELECT COUNT(*) FROM oc_timeline_event WHERE image_url = ? AND deleted = 0)
                + (SELECT COUNT(*) FROM oc_map_node WHERE image_url = ? AND deleted = 0)
                + (SELECT COUNT(*) FROM sys_user WHERE avatar_url = ? OR home_background = ?)
                """, Integer.class, url, url, url, url, url, url, url);
        return count != null && count > 0;
    }

    private String firstUrl(String sql, Object... args) {
        List<String> values = jdbcTemplate.queryForList(sql, String.class, args);
        return values.isEmpty() ? null : values.get(0);
    }

    private void addUrls(Set<String> target, List<String> values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                target.add(value);
            }
        }
    }
}
