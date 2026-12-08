package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.entity.Plan;
import com.ocreate.mapper.PlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlanLimitService {

    private final PlanMapper planMapper;
    private final ObjectMapper objectMapper;

    public PlanLimits limits(String planCode) {
        Plan plan = planMapper.selectOne(Wrappers.<Plan>lambdaQuery()
                .eq(Plan::getCode, planCode)
                .last("LIMIT 1"));
        if (plan == null || plan.getEntitlementsJson() == null) {
            return PlanLimits.FREE;
        }
        try {
            JsonNode node = objectMapper.readTree(plan.getEntitlementsJson());
            return new PlanLimits(
                    node.path("maxWorlds").asInt(1),
                    node.path("maxCharacters").asInt(5),
                    node.path("storageBytes").asLong(524288000L));
        } catch (Exception e) {
            return PlanLimits.FREE;
        }
    }

    public record PlanLimits(int maxWorlds, int maxCharacters, long storageBytes) {
        public static final PlanLimits FREE = new PlanLimits(1, 5, 524288000L);
    }
}
