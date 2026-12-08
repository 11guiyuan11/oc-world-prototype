package com.ocreate.vo;

import lombok.Data;

import java.util.List;

@Data
public class AiTimelineDraftResultVO {

    private String requestId;
    private String model;
    private int creditCost;
    private int balance;
    private List<AiTimelineDraftVO> drafts;
    private String rawContent;
}
