package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.dto.ShareCardRequest;
import com.ocreate.entity.Character;
import com.ocreate.entity.ShareCard;
import com.ocreate.entity.World;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.ShareCardMapper;
import com.ocreate.mapper.WorldMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.vo.PublicShareVO;
import com.ocreate.vo.ShareCardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShareCardService {

    private final ShareCardMapper shareCardMapper;
    private final CharacterMapper characterMapper;
    private final WorldMapper worldMapper;
    private final WorkspaceMapper workspaceMapper;
    private final CharacterService characterService;

    public ShareCardVO getByCharacter(Long userId, Long characterId) {
        characterService.requireCharacter(characterId, userId, false);
        ShareCard card = shareCardMapper.selectOne(Wrappers.<ShareCard>lambdaQuery()
                .eq(ShareCard::getCharacterId, characterId)
                .last("LIMIT 1"));
        if (card == null) {
            return null;
        }
        ShareCardVO vo = ShareCardVO.from(card);
        vo.setFields(normalizeFields(card.getFields()));
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public ShareCardVO save(Long userId, Long characterId, ShareCardRequest request) {
        Character character = characterService.requireCharacter(characterId, userId, true);
        World world = worldMapper.selectById(character.getWorldId());
        if (world == null) {
            throw new BusinessException(404, "DATA_6002", "世界观不存在");
        }
        ShareCard card = shareCardMapper.selectOne(Wrappers.<ShareCard>lambdaQuery()
                .eq(ShareCard::getCharacterId, characterId)
                .last("LIMIT 1"));
        if (card == null) {
            card = new ShareCard();
            card.setWorldId(world.getId());
            card.setWorkspaceId(world.getWorkspaceId());
            card.setUserId(userId);
            card.setCharacterId(characterId);
            card.setPublicSlug(generateSlug());
            card.setViewCount(0);
            card.setVisibility("UNLISTED");
            card.setTheme("violet");
            card.setLayout("card");
            apply(card, request);
            shareCardMapper.insert(card);
        } else {
            if (request.getVersion() == null) {
                throw new BusinessException(400, "DATA_6001", "缺少版本号，请刷新后重试");
            }
            card.setVersion(request.getVersion());
            apply(card, request);
            int rows = shareCardMapper.updateById(card);
            if (rows == 0) {
                throw new BusinessException(409, "DATA_6001", "展示卡已被其他请求修改，请刷新后重试");
            }
        }
        return ShareCardVO.from(shareCardMapper.selectById(card.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public PublicShareVO publicGet(String slug) {
        ShareCard card = shareCardMapper.selectOne(Wrappers.<ShareCard>lambdaQuery()
                .eq(ShareCard::getPublicSlug, slug)
                .last("LIMIT 1"));
        if (card == null) {
            throw new BusinessException(404, "SHARE_4001", "分享链接不存在或已失效");
        }
        Character character = characterMapper.selectById(card.getCharacterId());
        World world = worldMapper.selectById(card.getWorldId());
        if (character == null || world == null) {
            throw new BusinessException(404, "SHARE_4001", "分享内容不存在");
        }
        Workspace workspace = workspaceMapper.selectById(card.getWorkspaceId());
        boolean watermark = workspace == null || !"LIFETIME".equals(workspace.getPlanCode());

        shareCardMapper.incrementView(card.getId());

        Map<String, Boolean> fields = normalizeFields(card.getFields());
        boolean showAliases = !Boolean.FALSE.equals(fields.get("aliases"));
        boolean showFaction = !Boolean.FALSE.equals(fields.get("faction"));
        boolean showAge = !Boolean.FALSE.equals(fields.get("age"));
        boolean showAttributes = !Boolean.FALSE.equals(fields.get("attributes"));

        PublicShareVO vo = new PublicShareVO();
        vo.setWorldName(world.getName());
        vo.setWorldTagline(world.getTagline());
        vo.setEra(world.getEra());
        vo.setCalendarName(world.getCalendarName());
        vo.setCharacterName(character.getName());
        vo.setIdentity(character.getIdentity());
        vo.setIntro(character.getIntro());
        vo.setAvatarUrl(character.getAvatarUrl());
        vo.setThemeColor(character.getThemeColor());
        vo.setAliases(showAliases ? character.getAliases() : null);
        vo.setFaction(showFaction ? character.getFaction() : null);
        vo.setAge(showAge ? character.getAge() : null);
        vo.setTags(character.getPersonalityTags());
        vo.setAttributes(showAttributes ? character.getAttributes() : null);
        vo.setFields(fields);
        if (Boolean.FALSE.equals(fields.get("name"))) {
            vo.setCharacterName(null);
        }
        if (Boolean.FALSE.equals(fields.get("identity"))) {
            vo.setIdentity(null);
        }
        if (Boolean.FALSE.equals(fields.get("intro"))) {
            vo.setIntro(null);
        }
        if (Boolean.FALSE.equals(fields.get("avatar"))) {
            vo.setAvatarUrl(null);
        }
        if (Boolean.FALSE.equals(fields.get("tags"))) {
            vo.setTags(null);
        }
        vo.setTheme(card.getTheme());
        vo.setLayout(card.getLayout());
        vo.setSlug(card.getPublicSlug());
        vo.setViewCount((card.getViewCount() == null ? 0 : card.getViewCount()) + 1);
        vo.setWatermark(watermark);
        return vo;
    }

    private void apply(ShareCard card, ShareCardRequest request) {
        card.setFields(normalizeFields(request.getFields()));
        if (request.getTheme() != null) {
            card.setTheme(request.getTheme());
        }
        if (request.getLayout() != null) {
            card.setLayout(request.getLayout());
        }
        if (request.getVisibility() != null) {
            card.setVisibility(request.getVisibility());
        }
    }

    private Map<String, Boolean> normalizeFields(Map<String, Boolean> fields) {
        Map<String, Boolean> normalized = defaultFields();
        if (fields != null) {
            normalized.putAll(fields);
        }
        return normalized;
    }

    private Map<String, Boolean> defaultFields() {
        Map<String, Boolean> fields = new LinkedHashMap<>();
        fields.put("avatar", true);
        fields.put("name", true);
        fields.put("identity", true);
        fields.put("aliases", true);
        fields.put("faction", true);
        fields.put("age", true);
        fields.put("intro", true);
        fields.put("tags", true);
        fields.put("attributes", true);
        fields.put("world", true);
        return fields;
    }

    private String generateSlug() {
        for (int i = 0; i < 10; i++) {
            String slug = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            Long count = shareCardMapper.selectCount(Wrappers.<ShareCard>lambdaQuery()
                    .eq(ShareCard::getPublicSlug, slug));
            if (count == null || count == 0) {
                return slug;
            }
        }
        throw new BusinessException(500, "SHARE_4002", "生成分享链接失败，请重试");
    }
}
