package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.entity.Entitlement;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.EntitlementMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.vo.EntitlementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EntitlementService {

    private final EntitlementMapper entitlementMapper;
    private final WorkspaceMapper workspaceMapper;

    public Entitlement activeLifetime(Long userId) {
        return entitlementMapper.selectOne(Wrappers.<Entitlement>lambdaQuery()
                .eq(Entitlement::getUserId, userId)
                .eq(Entitlement::getPlanCode, "LIFETIME")
                .eq(Entitlement::getStatus, "ACTIVE")
                .and(w -> w.isNull(Entitlement::getEndTime)
                        .or()
                        .gt(Entitlement::getEndTime, LocalDateTime.now()))
                .last("LIMIT 1"));
    }

    public boolean hasLifetime(Long userId) {
        return activeLifetime(userId) != null;
    }

    public EntitlementVO current(Long userId) {
        return EntitlementVO.from(activeLifetime(userId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantLifetime(Long userId, String sourceType) {
        grantLifetime(userId, sourceType, 0L);
    }

    @Transactional(rollbackFor = Exception.class)
    public void grantLifetime(Long userId, String sourceType, Long sourceId) {
        if (hasLifetime(userId)) {
            return;
        }
        Entitlement entitlement = new Entitlement();
        entitlement.setUserId(userId);
        entitlement.setPlanCode("LIFETIME");
        entitlement.setSourceType(sourceType == null ? "ADMIN" : sourceType);
        entitlement.setSourceId(sourceId == null ? 0L : sourceId);
        entitlement.setStartTime(LocalDateTime.now());
        entitlement.setStatus("ACTIVE");
        entitlementMapper.insert(entitlement);

        workspaceMapper.update(null, Wrappers.<Workspace>lambdaUpdate()
                .eq(Workspace::getOwnerUserId, userId)
                .set(Workspace::getPlanCode, "LIFETIME")
                .set(Workspace::getStorageLimit, 5368709120L));
    }
}
