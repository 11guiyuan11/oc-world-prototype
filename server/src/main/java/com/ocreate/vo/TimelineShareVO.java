package com.ocreate.vo;

import com.ocreate.entity.TimelineShare;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TimelineShareVO {

    private Long id;
    private String slug;
    private String title;
    private String subtitle;
    private String themeColor;
    private Boolean showDescriptions;
    private Boolean showCharacters;
    private Boolean showImages;
    private Boolean showTags;
    private Boolean showLocations;
    private Boolean enabled;
    private Integer viewCount;
    private Integer version;
    private LocalDateTime updateTime;

    public static TimelineShareVO from(TimelineShare share) {
        TimelineShareVO vo = new TimelineShareVO();
        vo.setId(share.getId());
        vo.setSlug(share.getSlug());
        vo.setTitle(share.getTitle());
        vo.setSubtitle(share.getSubtitle());
        vo.setThemeColor(share.getThemeColor());
        vo.setShowDescriptions(flag(share.getShowDescriptions()));
        vo.setShowCharacters(flag(share.getShowCharacters()));
        vo.setShowImages(flag(share.getShowImages()));
        vo.setShowTags(flag(share.getShowTags()));
        vo.setShowLocations(flag(share.getShowLocations()));
        vo.setEnabled(flag(share.getEnabled()));
        vo.setViewCount(share.getViewCount());
        vo.setVersion(share.getVersion());
        vo.setUpdateTime(share.getUpdateTime());
        return vo;
    }

    private static Boolean flag(Integer value) {
        return value != null && value == 1;
    }
}
