package com.ocreate.vo;

import com.ocreate.entity.AiUsage;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiUsageVO {

    private Long id;
    private String feature;
    private String model;
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer creditCost;
    private Integer latencyMs;
    private String status;
    private LocalDateTime createTime;

    public static AiUsageVO from(AiUsage usage) {
        AiUsageVO vo = new AiUsageVO();
        vo.setId(usage.getId());
        vo.setFeature(usage.getFeature());
        vo.setModel(usage.getModel());
        vo.setPromptTokens(usage.getPromptTokens());
        vo.setCompletionTokens(usage.getCompletionTokens());
        vo.setCreditCost(usage.getCreditCost());
        vo.setLatencyMs(usage.getLatencyMs());
        vo.setStatus(usage.getStatus());
        vo.setCreateTime(usage.getCreateTime());
        return vo;
    }
}
