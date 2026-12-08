package com.ocreate.vo;

import lombok.Data;

@Data
public class CharacterRelationVO {

    private Long id;
    private Long otherId;
    private String otherName;
    private String otherAvatarUrl;
    private String type;
    private String label;
    private String color;
    private String note;
    private String direction;
}
