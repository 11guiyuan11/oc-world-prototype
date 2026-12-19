package com.ocreate.service;

import com.ocreate.entity.Entitlement;
import com.ocreate.mapper.EntitlementMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.WorkspaceMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntitlementServiceTest {

    @Mock
    private EntitlementMapper entitlementMapper;
    @Mock
    private WorkspaceMapper workspaceMapper;
    @Mock
    private SysUserMapper sysUserMapper;

    @InjectMocks
    private EntitlementService service;

    private Entitlement entitlement(String sourceType, long sourceId) {
        Entitlement entitlement = new Entitlement();
        entitlement.setUserId(7L);
        entitlement.setPlanCode("LIFETIME");
        entitlement.setSourceType(sourceType);
        entitlement.setSourceId(sourceId);
        entitlement.setStatus("ACTIVE");
        return entitlement;
    }

    @Test
    void grantForOrderLocksUserAndGrantsWhenAbsent() {
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(entitlementMapper.selectOne(any())).thenReturn(null);
        when(entitlementMapper.insert(any(Entitlement.class))).thenReturn(1);

        EntitlementService.LifetimeGrantResult result = service.grantLifetimeForOrder(7L, 10L);

        assertEquals(EntitlementService.LifetimeGrantResult.GRANTED, result);
        verify(sysUserMapper).lockById(7L);
        verify(entitlementMapper).insert(any(Entitlement.class));
        verify(workspaceMapper).update(isNull(), any());
    }

    @Test
    void grantForOrderReturnsDuplicateWhenOtherSourceExists() {
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(entitlementMapper.selectOne(any())).thenReturn(entitlement("ADMIN", 0L));

        EntitlementService.LifetimeGrantResult result = service.grantLifetimeForOrder(7L, 10L);

        assertEquals(EntitlementService.LifetimeGrantResult.DUPLICATE, result);
        verify(entitlementMapper, never()).insert(any(Entitlement.class));
        verify(workspaceMapper, never()).update(isNull(), any());
    }

    @Test
    void grantForOrderIsIdempotentForSameOrder() {
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(entitlementMapper.selectOne(any())).thenReturn(entitlement("ORDER", 10L));

        EntitlementService.LifetimeGrantResult result = service.grantLifetimeForOrder(7L, 10L);

        assertEquals(EntitlementService.LifetimeGrantResult.ALREADY_GRANTED, result);
        verify(entitlementMapper, never()).insert(any(Entitlement.class));
    }

    @Test
    void adminGrantSkipsWhenAlreadyLifetime() {
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(entitlementMapper.selectOne(any())).thenReturn(entitlement("ADMIN", 0L));

        service.grantLifetime(7L, "ADMIN");

        verify(sysUserMapper).lockById(7L);
        verify(entitlementMapper, never()).insert(any(Entitlement.class));
    }
}
