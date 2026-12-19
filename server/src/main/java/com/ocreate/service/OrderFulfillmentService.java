package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.PayOrderItem;
import com.ocreate.entity.PayOrderStatusLog;
import com.ocreate.entity.PayPayment;
import com.ocreate.mapper.PayOrderItemMapper;
import com.ocreate.mapper.PayOrderMapper;
import com.ocreate.mapper.PayOrderStatusLogMapper;
import com.ocreate.mapper.PayPaymentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderFulfillmentService {

    private final PayOrderMapper orderMapper;
    private final PayOrderItemMapper orderItemMapper;
    private final PayOrderStatusLogMapper statusLogMapper;
    private final PayPaymentMapper paymentMapper;
    private final EntitlementService entitlementService;
    private final CreditService creditService;

    /**
     * 支付成功后的唯一履约入口。
     *
     * <p>状态约定：
     * PENDING/CLOSED → FULFILLED（正常发放）
     * PENDING/CLOSED → DUPLICATE（买断权益已存在，未重复发放，等待管理员退款）
     * FULFILLED/DUPLICATE/REFUNDED 再次回调时幂等返回。
     * 允许 CLOSED → FULFILLED 是为了兜底“本地已超时关单、支付宝实际已扣款”的迟到回调。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    public PayOrder fulfill(String orderNo, String channelTxnId, BigDecimal paidAmount,
                            String buyerId, String rawNotify) {
        if (channelTxnId == null || channelTxnId.isBlank()) {
            throw new BusinessException(400, "PAY_4002", "渠道交易号不能为空");
        }
        PayOrder order = orderMapper.selectByOrderNoForUpdate(orderNo);
        if (order == null) {
            throw new BusinessException(404, "PAY_4004", "订单不存在");
        }
        if ("FULFILLED".equals(order.getStatus())
                || "DUPLICATE".equals(order.getStatus())
                || "REFUNDED".equals(order.getStatus())) {
            return order;
        }
        if (!"PENDING".equals(order.getStatus()) && !"CLOSED".equals(order.getStatus())) {
            throw new BusinessException(409, "PAY_4005", "订单当前状态不可履约");
        }
        if (paidAmount == null || order.getAmount().compareTo(paidAmount) != 0) {
            throw new BusinessException(400, "PAY_4003", "支付金额与订单金额不一致");
        }

        PayPayment existing = paymentMapper.selectOne(Wrappers.<PayPayment>lambdaQuery()
                .eq(PayPayment::getChannelTxnId, channelTxnId)
                .last("LIMIT 1"));
        if (existing != null && !order.getId().equals(existing.getOrderId())) {
            throw new BusinessException(409, "PAY_4006", "该支付流水已绑定其他订单");
        }
        if (existing == null) {
            PayPayment payment = new PayPayment();
            payment.setOrderId(order.getId());
            payment.setChannel(order.getChannel());
            payment.setOutTradeNo(order.getOrderNo());
            payment.setChannelTxnId(channelTxnId);
            payment.setAmount(paidAmount);
            payment.setStatus("SUCCESS");
            payment.setBuyerId(buyerId);
            payment.setRawNotify(rawNotify);
            payment.setNotifyTime(LocalDateTime.now());
            paymentMapper.insert(payment);
        }

        PayOrderItem item = orderItemMapper.selectOne(Wrappers.<PayOrderItem>lambdaQuery()
                .eq(PayOrderItem::getOrderId, order.getId())
                .last("LIMIT 1"));
        if (item == null) {
            throw new BusinessException(500, "PAY_5003", "订单商品快照缺失，无法履约");
        }

        String fromStatus = order.getStatus();
        String targetStatus = "FULFILLED";
        String remark = "支付确认，权益/点数已发放";
        if ("PLAN".equals(item.getItemType())) {
            EntitlementService.LifetimeGrantResult grantResult =
                    entitlementService.grantLifetimeForOrder(order.getUserId(), order.getId());
            if (grantResult == EntitlementService.LifetimeGrantResult.DUPLICATE) {
                targetStatus = "DUPLICATE";
                remark = "重复支付：用户已拥有买断权益，未重复发放，待管理员退款";
            }
        } else if ("CREDIT_PACK".equals(item.getItemType())) {
            creditService.grantPurchase(order.getUserId(), item.getPoints(), order.getId(), order.getOrderNo());
        } else {
            throw new BusinessException(500, "PAY_5004", "未知商品类型，无法履约");
        }

        LocalDateTime now = LocalDateTime.now();
        order.setStatus(targetStatus);
        order.setChannelTxnId(channelTxnId);
        order.setBuyerId(buyerId);
        order.setPayTime(now);
        if ("FULFILLED".equals(targetStatus)) {
            order.setFulfillTime(now);
        }
        int rows = orderMapper.updateById(order);
        if (rows == 0) {
            throw new BusinessException(409, "PAY_4007", "订单状态已变化，请重试");
        }

        PayOrderStatusLog statusLog = new PayOrderStatusLog();
        statusLog.setOrderId(order.getId());
        statusLog.setFromStatus(fromStatus);
        statusLog.setToStatus(targetStatus);
        statusLog.setOperatorType("SYSTEM");
        statusLog.setRemark(remark);
        statusLogMapper.insert(statusLog);

        if ("DUPLICATE".equals(targetStatus)) {
            log.warn("订单重复支付，等待管理员退款 orderNo={}, tradeNo={}, userId={}",
                    orderNo, channelTxnId, order.getUserId());
        } else {
            log.info("订单履约成功 orderNo={}, tradeNo={}, userId={}", orderNo, channelTxnId, order.getUserId());
        }
        return order;
    }

    /**
     * 关闭本地待支付订单。调用方应已确认支付宝侧交易已关闭或不存在。
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean close(String orderNo, String remark) {
        PayOrder order = orderMapper.selectByOrderNoForUpdate(orderNo);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            return false;
        }
        order.setStatus("CLOSED");
        if (orderMapper.updateById(order) == 0) {
            return false;
        }
        PayOrderStatusLog statusLog = new PayOrderStatusLog();
        statusLog.setOrderId(order.getId());
        statusLog.setFromStatus("PENDING");
        statusLog.setToStatus("CLOSED");
        statusLog.setOperatorType("SYSTEM");
        statusLog.setRemark(remark);
        statusLogMapper.insert(statusLog);
        return true;
    }
}
