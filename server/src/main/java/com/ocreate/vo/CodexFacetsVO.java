package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class CodexFacetsVO {
    private Integer total;
    private Integer pinned;
    private Integer withCover;
    private List<CodexFacetVO> categories;
    private List<CodexFacetVO> tags;
}
