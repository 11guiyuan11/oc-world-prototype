package com.ocreate.vo;

import com.ocreate.entity.AttributeItem;
import com.ocreate.entity.Character;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CharacterVO {

    private Long id;
    private Long worldId;
    private String name;
    private List<String> aliases;
    private String identity;
    private String age;
    private String faction;
    private String avatarUrl;
    private String themeColor;
    private String intro;
    private String longBio;
    private List<String> personalityTags;
    private String appearance;
    private List<AttributeItem> attributes;
    private List<String> taboos;
    private Boolean pinned;
    private Integer relationCount;
    private Integer eventCount;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static CharacterVO from(Character character) {
        CharacterVO vo = new CharacterVO();
        vo.setId(character.getId());
        vo.setWorldId(character.getWorldId());
        vo.setName(character.getName());
        vo.setAliases(character.getAliases());
        vo.setIdentity(character.getIdentity());
        vo.setAge(character.getAge());
        vo.setFaction(character.getFaction());
        vo.setAvatarUrl(character.getAvatarUrl());
        vo.setThemeColor(character.getThemeColor());
        vo.setIntro(character.getIntro());
        vo.setLongBio(character.getLongBio());
        vo.setPersonalityTags(character.getPersonalityTags());
        vo.setAppearance(character.getAppearance());
        vo.setAttributes(character.getAttributes());
        vo.setTaboos(character.getTaboos());
        vo.setPinned(character.getPinned() != null && character.getPinned() == 1);
        vo.setVersion(character.getVersion());
        vo.setCreateTime(character.getCreateTime());
        vo.setUpdateTime(character.getUpdateTime());
        return vo;
    }
}
