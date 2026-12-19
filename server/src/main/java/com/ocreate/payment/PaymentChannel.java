package com.ocreate.payment;

import com.ocreate.entity.PayOrder;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentChannel {

    String code();

    boolean configured();

    String configurationError();

    String createPagePay(PayOrder order);

    /**
     * 主动查询支付结果。查询失败必须返回 ERROR，不能与交易不存在混淆。
     */
    TradeQueryResult query(String orderNo);

    /**
     * 关闭支付宝侧交易，用于超时关单前确认用户无法继续支付。
     */
    CloseResult close(String orderNo);

    /**
     * 原路退款。refundNo 作为 out_request_no，支付宝侧按该编号幂等。
     */
    RefundResult refund(String orderNo, String refundNo, BigDecimal amount, String reason);

    boolean verifyNotify(Map<String, String> params);

    enum TradeQueryState {
        PAID,
        WAIT_PAY,
        CLOSED,
        NOT_EXIST,
        ERROR
    }

    record TradeQueryResult(TradeQueryState state, String tradeNo, String tradeStatus,
                            BigDecimal totalAmount, String buyerId) {
        public boolean paid() {
            return state == TradeQueryState.PAID;
        }
    }

    enum CloseState {
        CLOSED,
        NOT_EXIST,
        ERROR
    }

    record CloseResult(CloseState state, String message) {
        public boolean safeToClose() {
            return state == CloseState.CLOSED || state == CloseState.NOT_EXIST;
        }
    }

    record RefundResult(boolean success, String message) {
    }
}
