package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class CharacterFacetsVO {
    private Integer total;
    private Integer pinned;
    private Integer withAvatar;
    private List<CharacterFacetVO> factions;
    private List<CharacterFacetVO> tags;
}
