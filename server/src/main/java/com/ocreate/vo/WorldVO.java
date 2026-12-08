package com.ocreate.vo;

import com.ocreate.entity.World;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorldVO {

    private Long id;
    private Long workspaceId;
    private String name;
    private String tagline;
    private List<String> genreTags;
    private String era;
    private String calendarName;
    private Integer calendarStart;
    private String coverUrl;
    private String description;
    private String visibility;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static WorldVO from(World world) {
        WorldVO vo = new WorldVO();
        vo.setId(world.getId());
        vo.setWorkspaceId(world.getWorkspaceId());
        vo.setName(world.getName());
        vo.setTagline(world.getTagline());
        vo.setGenreTags(world.getGenreTags());
        vo.setEra(world.getEra());
        vo.setCalendarName(world.getCalendarName());
        vo.setCalendarStart(world.getCalendarStart());
        vo.setCoverUrl(world.getCoverUrl());
        vo.setDescription(world.getDescription());
        vo.setVisibility(world.getVisibility());
        vo.setVersion(world.getVersion());
        vo.setCreateTime(world.getCreateTime());
        vo.setUpdateTime(world.getUpdateTime());
        return vo;
    }
}
