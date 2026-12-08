package com.ocreate.vo;

import lombok.Data;

@Data
public class PublicTimelineEraVO {

    private Long id;
    private String name;
    private Integer startYear;
    private Integer endYear;
    private String color;
    private String description;
}
