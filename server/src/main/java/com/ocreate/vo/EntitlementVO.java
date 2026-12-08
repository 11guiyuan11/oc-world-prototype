package com.ocreate.vo;

import com.ocreate.entity.Entitlement;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EntitlementVO {

    private String planCode;
    private boolean active;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public static EntitlementVO from(Entitlement entitlement) {
        if (entitlement == null) {
            return null;
        }
        EntitlementVO vo = new EntitlementVO();
        vo.setPlanCode(entitlement.getPlanCode());
        vo.setActive("ACTIVE".equals(entitlement.getStatus()));
        vo.setStartTime(entitlement.getStartTime());
        vo.setEndTime(entitlement.getEndTime());
        return vo;
    }
}
