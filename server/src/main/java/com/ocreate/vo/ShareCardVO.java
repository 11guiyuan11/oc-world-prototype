package com.ocreate.vo;

import com.ocreate.entity.ShareCard;
import lombok.Data;

import java.util.Map;

@Data
public class ShareCardVO {

    private Long id;
    private Long characterId;
    private Map<String, Boolean> fields;
    private String theme;
    private String layout;
    private String publicSlug;
    private String publicPath;
    private String visibility;
    private Integer viewCount;
    private Integer version;

    public static ShareCardVO from(ShareCard card) {
        ShareCardVO vo = new ShareCardVO();
        vo.setId(card.getId());
        vo.setCharacterId(card.getCharacterId());
        vo.setFields(card.getFields());
        vo.setTheme(card.getTheme());
        vo.setLayout(card.getLayout());
        vo.setPublicSlug(card.getPublicSlug());
        vo.setPublicPath(card.getPublicSlug() == null ? null : "/share/" + card.getPublicSlug());
        vo.setVisibility(card.getVisibility());
        vo.setViewCount(card.getViewCount());
        vo.setVersion(card.getVersion());
        return vo;
    }
}
