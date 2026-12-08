package com.ocreate.vo;

import com.ocreate.entity.CodexEntry;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CodexEntryVO {

    private Long id;
    private String category;
    private String title;
    private String summary;
    private String coverUrl;
    private String content;
    private List<String> tags;
    private Boolean pinned;
    private Integer version;
    private LocalDateTime updateTime;

    public static CodexEntryVO from(CodexEntry entry) {
        CodexEntryVO vo = new CodexEntryVO();
        vo.setId(entry.getId());
        vo.setCategory(entry.getCategory());
        vo.setTitle(entry.getTitle());
        vo.setSummary(entry.getSummary());
        vo.setCoverUrl(entry.getCoverUrl());
        vo.setContent(entry.getContent());
        vo.setTags(entry.getTags());
        vo.setPinned(entry.getPinned() != null && entry.getPinned() == 1);
        vo.setVersion(entry.getVersion());
        vo.setUpdateTime(entry.getUpdateTime());
        return vo;
    }
}
