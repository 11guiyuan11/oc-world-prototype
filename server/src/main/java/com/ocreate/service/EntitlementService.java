package com.ocreate.service;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.entity.Entitlement;
import com.ocreate.entity.Workspace;
import com.ocreate.mapper.EntitlementMapper;
import com.ocreate.mapper.SysUserMapper;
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
    private final SysUserMapper sysUserMapper;

    public enum LifetimeGrantResult {
        GRANTED,
        ALREADY_GRANTED,
        DUPLICATE
    }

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
        sysUserMapper.lockById(userId);
        if (hasLifetime(userId)) {
            return;
        }
        insertLifetime(userId, sourceType, sourceId);
    }

    /**
     * 订单履约专用：在用户行锁内判断权益是否已存在。
     * 若已有来自其他订单/管理员赠送的买断权益，返回 DUPLICATE，调用方应将订单标记为重复支付并走退款。
     */
    @Transactional(rollbackFor = Exception.class)
    public LifetimeGrantResult grantLifetimeForOrder(Long userId, Long orderId) {
        sysUserMapper.lockById(userId);
        Entitlement active = activeLifetime(userId);
        if (active != null) {
            if ("ORDER".equals(active.getSourceType()) && orderId != null && orderId.equals(active.getSourceId())) {
                return LifetimeGrantResult.ALREADY_GRANTED;
            }
            return LifetimeGrantResult.DUPLICATE;
        }
        insertLifetime(userId, "ORDER", orderId);
        return LifetimeGrantResult.GRANTED;
    }

    private void insertLifetime(Long userId, String sourceType, Long sourceId) {
        Entitlement entitlement = new Entitlement();
        entitlement.setUserId(userId);
        entitlement.setPlanCode("LIFETIME");
        entitlement.setSourceType(sourceType == null ? "ADMIN" : sourceType);
        entitlement.setSourceId(sourceId == null ? 0L : sourceId);
        entitlement.setStartTime(LocalDateTime.now());
        entitlement.setStatus("ACTIVE");
        entitlementMapper.insert(entitlement);

        workspaceMapper.update(null, new UpdateWrapper<Workspace>()
                .eq("owner_user_id", userId)
                .set("plan_code", "LIFETIME")
                .set("storage_limit", 5368709120L));
    }
}
