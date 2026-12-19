package com.ocreate.service;

import com.ocreate.common.exception.BusinessException;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.PayOrderItem;
import com.ocreate.entity.PayOrderStatusLog;
import com.ocreate.entity.PayPayment;
import com.ocreate.mapper.PayOrderItemMapper;
import com.ocreate.mapper.PayOrderMapper;
import com.ocreate.mapper.PayOrderStatusLogMapper;
import com.ocreate.mapper.PayPaymentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderFulfillmentServiceTest {

    @Mock
    private PayOrderMapper orderMapper;
    @Mock
    private PayOrderItemMapper orderItemMapper;
    @Mock
    private PayOrderStatusLogMapper statusLogMapper;
    @Mock
    private PayPaymentMapper paymentMapper;
    @Mock
    private EntitlementService entitlementService;
    @Mock
    private CreditService creditService;

    @InjectMocks
    private OrderFulfillmentService service;

    @BeforeEach
    void baseStubs() {
        org.mockito.Mockito.lenient().when(paymentMapper.selectOne(any())).thenReturn(null);
        org.mockito.Mockito.lenient().when(paymentMapper.insert(any(PayPayment.class))).thenReturn(1);
        org.mockito.Mockito.lenient().when(statusLogMapper.insert(any(PayOrderStatusLog.class))).thenReturn(1);
    }

    private PayOrder order(String status, String itemType) {
        PayOrder order = new PayOrder();
        order.setId(10L);
        order.setOrderNo("OC20261219000000123456");
        order.setUserId(7L);
        order.setItemType(itemType);
        order.setItemCode("PLAN".equals(itemType) ? "LIFETIME" : "CREDIT_60");
        order.setItemName("LIFETIME".equals(order.getItemCode()) ? "买断版" : "体验包");
        order.setAmount(new BigDecimal("68.00"));
        order.setStatus(status);
        order.setChannel("ALIPAY");
        order.setExpireTime(LocalDateTime.now().minusMinutes(1));
        return order;
    }

    private PayOrderItem item(String itemType, Integer points) {
        PayOrderItem item = new PayOrderItem();
        item.setOrderId(10L);
        item.setItemType(itemType);
        item.setPoints(points);
        item.setPrice(new BigDecimal("68.00"));
        return item;
    }

    @Test
    void latePaidClosedCreditOrderIsFulfilled() {
        PayOrder order = order("CLOSED", "CREDIT_PACK");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(item("CREDIT_PACK", 60));
        when(orderMapper.updateById(any(PayOrder.class))).thenReturn(1);

        PayOrder result = service.fulfill(order.getOrderNo(), "TRADE-1", new BigDecimal("68.00"),
                "BUYER-1", "{\"trade_status\":\"TRADE_SUCCESS\"}");

        assertEquals("FULFILLED", result.getStatus());
        assertNotNull(result.getPayTime());
        assertNotNull(result.getFulfillTime());
        verify(creditService).grantPurchase(eq(7L), eq(60), eq(10L), eq(order.getOrderNo()));

        ArgumentCaptor<PayOrderStatusLog> logCaptor = ArgumentCaptor.forClass(PayOrderStatusLog.class);
        verify(statusLogMapper).insert(logCaptor.capture());
        assertEquals("CLOSED", logCaptor.getValue().getFromStatus());
        assertEquals("FULFILLED", logCaptor.getValue().getToStatus());
    }

    @Test
    void duplicateLifetimePaymentIsMarkedDuplicateWithoutGrant() {
        PayOrder order = order("PENDING", "PLAN");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(item("PLAN", null));
        when(entitlementService.grantLifetimeForOrder(7L, 10L))
                .thenReturn(EntitlementService.LifetimeGrantResult.DUPLICATE);
        when(orderMapper.updateById(any(PayOrder.class))).thenReturn(1);

        PayOrder result = service.fulfill(order.getOrderNo(), "TRADE-2", new BigDecimal("68.00"),
                "BUYER-1", "{}");

        assertEquals("DUPLICATE", result.getStatus());
        assertNotNull(result.getPayTime());
        assertNull(result.getFulfillTime());
        verify(entitlementService, never()).grantLifetime(anyLong(), anyString(), anyLong());

        ArgumentCaptor<PayOrderStatusLog> logCaptor = ArgumentCaptor.forClass(PayOrderStatusLog.class);
        verify(statusLogMapper).insert(logCaptor.capture());
        assertEquals("DUPLICATE", logCaptor.getValue().getToStatus());
        assertTrue(logCaptor.getValue().getRemark().contains("重复支付"));
    }

    @Test
    void alreadyFulfilledOrderIsIdempotent() {
        PayOrder order = order("FULFILLED", "PLAN");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);

        PayOrder result = service.fulfill(order.getOrderNo(), "TRADE-3", new BigDecimal("68.00"),
                "BUYER-1", "{}");

        assertEquals("FULFILLED", result.getStatus());
        verify(orderMapper, never()).updateById(any(PayOrder.class));
        verify(paymentMapper, never()).insert(any(PayPayment.class));
        verify(entitlementService, never()).grantLifetimeForOrder(anyLong(), anyLong());
    }

    @Test
    void amountMismatchIsRejected() {
        PayOrder order = order("PENDING", "PLAN");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);

        BusinessException error = assertThrows(BusinessException.class, () ->
                service.fulfill(order.getOrderNo(), "TRADE-4", new BigDecimal("67.99"), "BUYER-1", "{}"));

        assertEquals("PAY_4003", error.getBizCode());
        verify(orderMapper, never()).updateById(any(PayOrder.class));
    }

    @Test
    void closeMovesPendingOrderToClosedWithLog() {
        PayOrder order = order("PENDING", "PLAN");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);
        when(orderMapper.updateById(any(PayOrder.class))).thenReturn(1);

        boolean closed = service.close(order.getOrderNo(), "支付宝交易已关闭");

        assertTrue(closed);
        assertEquals("CLOSED", order.getStatus());
        ArgumentCaptor<PayOrderStatusLog> logCaptor = ArgumentCaptor.forClass(PayOrderStatusLog.class);
        verify(statusLogMapper).insert(logCaptor.capture());
        assertEquals("CLOSED", logCaptor.getValue().getToStatus());
    }

    @Test
    void closeDoesNotTouchFulfilledOrder() {
        PayOrder order = order("FULFILLED", "PLAN");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);

        boolean closed = service.close(order.getOrderNo(), "late close");

        assertFalse(closed);
        verify(orderMapper, never()).updateById(any(PayOrder.class));
    }
}
