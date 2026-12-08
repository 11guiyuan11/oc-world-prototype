package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class CharacterProfileVO {

    private CharacterVO character;
    private List<CharacterRelationVO> relations;
    private List<TimelineEventVO> events;
}
