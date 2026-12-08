package com.ocreate.vo;

import lombok.Data;

@Data
public class AiResultVO {

    private String requestId;
    private String content;
    private int creditCost;
    private int balance;
    private String model;
}
