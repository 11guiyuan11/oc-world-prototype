package com.ocreate.service;

import com.ocreate.common.exception.BusinessException;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.PayOrderStatusLog;
import com.ocreate.entity.PayPayment;
import com.ocreate.entity.PayRefund;
import com.ocreate.entity.SysUser;
import com.ocreate.mapper.PayOrderItemMapper;
import com.ocreate.mapper.PayOrderMapper;
import com.ocreate.mapper.PayOrderStatusLogMapper;
import com.ocreate.mapper.PayPaymentMapper;
import com.ocreate.mapper.PayRefundMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.payment.PaymentChannel;
import com.ocreate.vo.AdminOrderDetailVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminOrderServiceTest {

    @Mock
    private PayOrderMapper orderMapper;
    @Mock
    private PayOrderItemMapper orderItemMapper;
    @Mock
    private PayPaymentMapper paymentMapper;
    @Mock
    private PayOrderStatusLogMapper statusLogMapper;
    @Mock
    private PayRefundMapper refundMapper;
    @Mock
    private SysUserMapper userMapper;
    @Mock
    private PaymentChannel paymentChannel;
    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private AdminOrderService service;

    private PayOrder duplicateOrder() {
        PayOrder order = new PayOrder();
        order.setId(10L);
        order.setOrderNo("OC20261219000000123456");
        order.setUserId(7L);
        order.setItemType("PLAN");
        order.setItemCode("LIFETIME");
        order.setItemName("买断版");
        order.setAmount(new BigDecimal("68.00"));
        order.setStatus("DUPLICATE");
        order.setChannel("ALIPAY");
        order.setChannelTxnId("TRADE-1");
        order.setPayTime(LocalDateTime.now());
        order.setCreateTime(LocalDateTime.now());
        return order;
    }

    private PayPayment payment() {
        PayPayment payment = new PayPayment();
        payment.setId(20L);
        payment.setOrderId(10L);
        payment.setChannel("ALIPAY");
        payment.setChannelTxnId("TRADE-1");
        payment.setAmount(new BigDecimal("68.00"));
        payment.setStatus("SUCCESS");
        return payment;
    }

    private void detailStubs(PayOrder order, PayPayment payment, PayRefund refund) {
        when(orderMapper.selectByOrderNo(order.getOrderNo())).thenReturn(order);
        SysUser user = new SysUser();
        user.setId(7L);
        user.setEmail("demo@ocreate.local");
        user.setNickname("演示创作者");
        when(userMapper.selectById(7L)).thenReturn(user);
        when(paymentMapper.selectList(any())).thenReturn(List.of(payment));
        when(statusLogMapper.selectList(any())).thenReturn(List.of(new PayOrderStatusLog()));
        when(refundMapper.selectList(any())).thenReturn(List.of(refund));
    }

    @Test
    void refundDuplicateOrderMarksOrderPaymentAndRefund() {
        PayOrder order = duplicateOrder();
        PayPayment payment = payment();
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);
        when(paymentMapper.selectOne(any())).thenReturn(payment);
        when(refundMapper.selectOne(any())).thenReturn(null);
        when(refundMapper.insert(any(PayRefund.class))).thenReturn(1);
        when(refundMapper.updateById(any(PayRefund.class))).thenReturn(1);
        when(paymentChannel.configured()).thenReturn(true);
        when(paymentChannel.refund(eq(order.getOrderNo()), eq("RF" + order.getOrderNo()),
                eq(new BigDecimal("68.00")), anyString()))
                .thenReturn(new PaymentChannel.RefundResult(true, "退款成功"));
        when(orderMapper.updateById(any(PayOrder.class))).thenReturn(1);
        when(paymentMapper.updateById(any(PayPayment.class))).thenReturn(1);
        when(statusLogMapper.insert(any(PayOrderStatusLog.class))).thenReturn(1);

        PayRefund refund = new PayRefund();
        refund.setRefundNo("RF" + order.getOrderNo());
        refund.setOrderId(10L);
        refund.setStatus("SUCCESS");
        refund.setAmount(new BigDecimal("68.00"));
        detailStubs(order, payment, refund);

        AdminOrderDetailVO detail = service.refund(order.getOrderNo(), "重复支付", 1L);

        assertEquals("REFUNDED", order.getStatus());
        assertEquals("REFUNDED", payment.getStatus());
        assertEquals("REFUNDED", detail.getOrder().getStatus());
        ArgumentCaptor<PayRefund> refundCaptor = ArgumentCaptor.forClass(PayRefund.class);
        verify(refundMapper).insert(refundCaptor.capture());
        assertEquals("RF" + order.getOrderNo(), refundCaptor.getValue().getRefundNo());
        ArgumentCaptor<PayOrderStatusLog> logCaptor = ArgumentCaptor.forClass(PayOrderStatusLog.class);
        verify(statusLogMapper).insert(logCaptor.capture());
        assertEquals("DUPLICATE", logCaptor.getValue().getFromStatus());
        assertEquals("REFUNDED", logCaptor.getValue().getToStatus());
    }

    @Test
    void refundRejectsFulfilledOrder() {
        PayOrder order = duplicateOrder();
        order.setStatus("FULFILLED");
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.refund(order.getOrderNo(), "无理由", 1L));

        assertEquals("PAY_4020", error.getBizCode());
        verify(paymentChannel, never()).refund(anyString(), anyString(), any(), anyString());
    }

    @Test
    void failedRefundKeepsOrderDuplicateAndRecordsFailure() {
        PayOrder order = duplicateOrder();
        PayPayment payment = payment();
        when(orderMapper.selectByOrderNoForUpdate(order.getOrderNo())).thenReturn(order);
        when(paymentMapper.selectOne(any())).thenReturn(payment);
        when(refundMapper.selectOne(any())).thenReturn(null);
        when(refundMapper.insert(any(PayRefund.class))).thenReturn(1);
        when(refundMapper.updateById(any(PayRefund.class))).thenReturn(1);
        when(paymentChannel.configured()).thenReturn(true);
        when(paymentChannel.refund(anyString(), anyString(), any(), anyString()))
                .thenReturn(new PaymentChannel.RefundResult(false, "余额不足"));

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.refund(order.getOrderNo(), "重复支付", 1L));

        assertEquals("PAY_4022", error.getBizCode());
        assertTrue(error.getMessage().contains("余额不足"));
        assertEquals("DUPLICATE", order.getStatus());
        ArgumentCaptor<PayRefund> refundCaptor = ArgumentCaptor.forClass(PayRefund.class);
        verify(refundMapper).updateById(refundCaptor.capture());
        assertEquals("FAILED", refundCaptor.getValue().getStatus());
        verify(orderMapper, never()).updateById(any(PayOrder.class));
        verify(paymentMapper, never()).updateById(any(PayPayment.class));
    }
}
