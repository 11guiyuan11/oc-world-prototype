package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class AiCheckIssueVO {

    private String severity;
    private String category;
    private String title;
    private String quote;
    private String analysis;
    private String suggestion;
    private List<String> involved;
}
