package com.ocreate.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.config.AlipayProperties;
import com.ocreate.dto.CreateOrderRequest;
import com.ocreate.entity.CreditPack;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.PayOrderItem;
import com.ocreate.payment.PaymentChannel;
import com.ocreate.vo.OrderCreateVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
class PaymentServiceTest {

    @Mock
    private com.ocreate.mapper.PayOrderMapper orderMapper;
    @Mock
    private com.ocreate.mapper.PayOrderItemMapper orderItemMapper;
    @Mock
    private com.ocreate.mapper.PayOrderStatusLogMapper statusLogMapper;
    @Mock
    private com.ocreate.mapper.PlanMapper planMapper;
    @Mock
    private com.ocreate.mapper.CreditPackMapper creditPackMapper;
    @Mock
    private com.ocreate.mapper.SysUserMapper sysUserMapper;
    @Mock
    private PaymentChannel paymentChannel;
    @Mock
    private OrderFulfillmentService fulfillmentService;
    @Mock
    private EntitlementService entitlementService;
    @Mock
    private AlipayProperties alipayProperties;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private PaymentService service;

    private PayOrder order(String status, String itemType) {
        PayOrder order = new PayOrder();
        order.setId(10L);
        order.setOrderNo("OC20261219000000123456");
        order.setUserId(7L);
        order.setItemType(itemType);
        order.setItemCode("PLAN".equals(itemType) ? "LIFETIME" : "CREDIT_60");
        order.setItemName("PLAN".equals(itemType) ? "买断版" : "体验包");
        order.setAmount(new BigDecimal("68.00"));
        order.setStatus(status);
        order.setChannel("ALIPAY");
        order.setExpireTime(LocalDateTime.now().plusMinutes(10));
        return order;
    }

    private Map<String, String> notifyParams() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("app_id", "APP-1");
        params.put("seller_id", "SELLER-1");
        params.put("out_trade_no", "OC20261219000000123456");
        params.put("trade_no", "TRADE-1");
        params.put("trade_status", "TRADE_SUCCESS");
        params.put("total_amount", "68.00");
        params.put("buyer_id", "BUYER-1");
        return params;
    }

    private void notifyStubs(Map<String, String> params) {
        when(paymentChannel.verifyNotify(params)).thenReturn(true);
        when(alipayProperties.getAppId()).thenReturn("APP-1");
        when(alipayProperties.getSellerId()).thenReturn("SELLER-1");
        when(fulfillmentService.fulfill(anyString(), anyString(), any(), anyString(), anyString()))
                .thenReturn(order("FULFILLED", "PLAN"));
    }

    @Test
    void notifyWithValidSignatureAndSellerFulfills() {
        Map<String, String> params = notifyParams();
        notifyStubs(params);

        String result = service.handleNotify(params);

        assertEquals("success", result);
        verify(fulfillmentService).fulfill(eq("OC20261219000000123456"), eq("TRADE-1"),
                eq(new BigDecimal("68.00")), eq("BUYER-1"), anyString());
    }

    @Test
    void notifyRejectsBadSignature() {
        Map<String, String> params = notifyParams();
        when(paymentChannel.verifyNotify(params)).thenReturn(false);

        assertEquals("failure", service.handleNotify(params));
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void notifyRejectsMissingSellerId() {
        Map<String, String> params = notifyParams();
        params.remove("seller_id");
        when(paymentChannel.verifyNotify(params)).thenReturn(true);
        when(alipayProperties.getAppId()).thenReturn("APP-1");

        assertEquals("failure", service.handleNotify(params));
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void notifyRejectsWrongSellerId() {
        Map<String, String> params = notifyParams();
        params.put("seller_id", "OTHER-SELLER");
        when(paymentChannel.verifyNotify(params)).thenReturn(true);
        when(alipayProperties.getAppId()).thenReturn("APP-1");
        when(alipayProperties.getSellerId()).thenReturn("SELLER-1");

        assertEquals("failure", service.handleNotify(params));
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void notifyRejectsWrongAppId() {
        Map<String, String> params = notifyParams();
        params.put("app_id", "OTHER-APP");
        when(paymentChannel.verifyNotify(params)).thenReturn(true);

        assertEquals("failure", service.handleNotify(params));
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void notifyClosedTradeClosesPendingOrder() {
        Map<String, String> params = notifyParams();
        params.put("trade_status", "TRADE_CLOSED");
        when(paymentChannel.verifyNotify(params)).thenReturn(true);
        when(alipayProperties.getAppId()).thenReturn("APP-1");
        when(alipayProperties.getSellerId()).thenReturn("SELLER-1");

        assertEquals("success", service.handleNotify(params));
        verify(fulfillmentService).close("OC20261219000000123456", "支付宝交易关闭");
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void notifyRejectsMalformedAmount() {
        Map<String, String> params = notifyParams();
        params.put("total_amount", "not-a-number");
        when(paymentChannel.verifyNotify(params)).thenReturn(true);
        when(alipayProperties.getAppId()).thenReturn("APP-1");
        when(alipayProperties.getSellerId()).thenReturn("SELLER-1");

        assertEquals("failure", service.handleNotify(params));
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void expiredOrderPaidOnAlipayIsFulfilledBeforeClose() {
        PayOrder order = order("PENDING", "PLAN");
        when(paymentChannel.configured()).thenReturn(true);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(paymentChannel.query(order.getOrderNo())).thenReturn(new PaymentChannel.TradeQueryResult(
                PaymentChannel.TradeQueryState.PAID, "TRADE-9", "TRADE_SUCCESS",
                new BigDecimal("68.00"), "BUYER-1"));

        service.closeExpiredOrders();

        verify(fulfillmentService).fulfill(eq(order.getOrderNo()), eq("TRADE-9"),
                eq(new BigDecimal("68.00")), eq("BUYER-1"), anyString());
        verify(fulfillmentService, never()).close(anyString(), anyString());
    }

    @Test
    void expiredOrderQueryErrorIsNotClosed() {
        PayOrder order = order("PENDING", "PLAN");
        when(paymentChannel.configured()).thenReturn(true);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(paymentChannel.query(order.getOrderNo())).thenReturn(new PaymentChannel.TradeQueryResult(
                PaymentChannel.TradeQueryState.ERROR, null, null, null, null));

        service.closeExpiredOrders();

        verify(fulfillmentService, never()).close(anyString(), anyString());
        verify(fulfillmentService, never()).fulfill(anyString(), anyString(), any(), anyString(), anyString());
    }

    @Test
    void expiredWaitPayOrderIsClosedOnProviderThenLocally() {
        PayOrder order = order("PENDING", "PLAN");
        when(paymentChannel.configured()).thenReturn(true);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(paymentChannel.query(order.getOrderNo())).thenReturn(new PaymentChannel.TradeQueryResult(
                PaymentChannel.TradeQueryState.WAIT_PAY, null, "WAIT_BUYER_PAY", null, null));
        when(paymentChannel.close(order.getOrderNo()))
                .thenReturn(new PaymentChannel.CloseResult(PaymentChannel.CloseState.CLOSED, "已关闭"));

        service.closeExpiredOrders();

        verify(fulfillmentService).close(eq(order.getOrderNo()), anyString());
    }

    @Test
    void expiredWaitPayOrderIsKeptWhenProviderCloseFails() {
        PayOrder order = order("PENDING", "PLAN");
        when(paymentChannel.configured()).thenReturn(true);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(paymentChannel.query(order.getOrderNo())).thenReturn(new PaymentChannel.TradeQueryResult(
                PaymentChannel.TradeQueryState.WAIT_PAY, null, "WAIT_BUYER_PAY", null, null));
        when(paymentChannel.close(order.getOrderNo()))
                .thenReturn(new PaymentChannel.CloseResult(PaymentChannel.CloseState.ERROR, "close failed"));

        service.closeExpiredOrders();

        verify(fulfillmentService, never()).close(anyString(), anyString());
    }

    @Test
    void createOrderReusesPendingLifetimeOrder() {
        PayOrder pending = order("PENDING", "PLAN");
        when(paymentChannel.configured()).thenReturn(true);
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(orderMapper.selectOne(any())).thenReturn(null, pending);
        when(paymentChannel.createPagePay(pending)).thenReturn("<form>pay</form>");

        CreateOrderRequest request = new CreateOrderRequest();
        request.setItemType("PLAN");
        request.setItemCode("LIFETIME");
        OrderCreateVO result = service.createOrder(7L, request, "idem-key-1");

        assertEquals(pending.getOrderNo(), result.getOrderNo());
        assertEquals("<form>pay</form>", result.getPayHtml());
        verify(orderMapper, never()).insert(any(PayOrder.class));
    }

    @Test
    void createOrderIdempotencyReturnsFulfilledOrder() {
        PayOrder fulfilled = order("FULFILLED", "PLAN");
        when(paymentChannel.configured()).thenReturn(true);
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(orderMapper.selectOne(any())).thenReturn(fulfilled);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setItemType("PLAN");
        request.setItemCode("LIFETIME");
        OrderCreateVO result = service.createOrder(7L, request, "idem-key-2");

        assertTrue(result.isAlreadyFulfilled());
        verify(orderMapper, never()).insert(any(PayOrder.class));
    }

    @Test
    void createOrderExpiredPendingLifetimeIsRejected() {
        PayOrder pending = order("PENDING", "PLAN");
        pending.setExpireTime(LocalDateTime.now().minusMinutes(1));
        when(paymentChannel.configured()).thenReturn(true);
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(orderMapper.selectOne(any())).thenReturn(null, pending);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setItemType("PLAN");
        request.setItemCode("LIFETIME");
        BusinessException error = assertThrows(BusinessException.class,
                () -> service.createOrder(7L, request, "idem-key-3"));

        assertEquals("PAY_4015", error.getBizCode());
        verify(orderMapper, never()).insert(any(PayOrder.class));
    }

    @Test
    void createOrderDuplicateKeyRaceReturnsExistingOrder() {
        PayOrder existing = order("PENDING", "CREDIT_PACK");
        existing.setIdempotencyKey("idem-race");
        when(paymentChannel.configured()).thenReturn(true);
        when(sysUserMapper.lockById(7L)).thenReturn(7L);
        when(orderMapper.selectOne(any())).thenReturn(null, existing);

        CreditPack pack = new CreditPack();
        pack.setCode("CREDIT_60");
        pack.setName("体验包");
        pack.setPrice(new BigDecimal("6.00"));
        pack.setPoints(60);
        when(creditPackMapper.selectOne(any())).thenReturn(pack);
        when(orderMapper.insert(any(PayOrder.class))).thenThrow(new DuplicateKeyException("dup"));
        when(paymentChannel.createPagePay(existing)).thenReturn("<form>existing</form>");

        CreateOrderRequest request = new CreateOrderRequest();
        request.setItemType("CREDIT_PACK");
        request.setItemCode("CREDIT_60");
        OrderCreateVO result = service.createOrder(7L, request, "idem-race");

        assertEquals(existing.getOrderNo(), result.getOrderNo());
        assertEquals("<form>existing</form>", result.getPayHtml());
        verify(orderItemMapper, never()).insert(any(PayOrderItem.class));
    }

    @Test
    void resumePayReturnsPayHtmlForPendingOrder() {
        PayOrder pending = order("PENDING", "CREDIT_PACK");
        when(paymentChannel.configured()).thenReturn(true);
        when(orderMapper.selectByOrderNo(pending.getOrderNo())).thenReturn(pending);
        when(paymentChannel.createPagePay(pending)).thenReturn("<form>resume</form>");

        OrderCreateVO result = service.resumePay(7L, pending.getOrderNo());

        assertEquals("<form>resume</form>", result.getPayHtml());
        assertFalse(result.isAlreadyFulfilled());
    }

    @Test
    void resumePayRejectsClosedOrder() {
        PayOrder closed = order("CLOSED", "CREDIT_PACK");
        when(paymentChannel.configured()).thenReturn(true);
        when(orderMapper.selectByOrderNo(closed.getOrderNo())).thenReturn(closed);

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.resumePay(7L, closed.getOrderNo()));
        assertEquals("PAY_4010", error.getBizCode());
        verify(paymentChannel, never()).createPagePay(any(PayOrder.class));
    }
}
