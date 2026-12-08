package com.ocreate.vo;

import com.ocreate.entity.AttributeItem;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PublicShareVO {

    private String worldName;
    private String worldTagline;
    private String era;
    private String calendarName;
    private String characterName;
    private String identity;
    private String intro;
    private String avatarUrl;
    private String themeColor;
    private List<String> aliases;
    private String faction;
    private String age;
    private List<String> tags;
    private List<AttributeItem> attributes;
    private Map<String, Boolean> fields;
    private String theme;
    private String layout;
    private String slug;
    private Integer viewCount;
    private boolean watermark;
}
