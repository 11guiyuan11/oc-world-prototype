package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class AiCheckResultVO {

    private String requestId;
    private String content;
    private int creditCost;
    private int balance;
    private String model;
    private String summary;
    private List<AiCheckIssueVO> issues;
    private List<String> suggestions;
}
