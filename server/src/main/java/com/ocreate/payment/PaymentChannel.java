package com.ocreate.payment;

import com.ocreate.entity.PayOrder;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentChannel {

    String code();

    boolean configured();

    String configurationError();

    String createPagePay(PayOrder order);

    TradeQueryResult query(String orderNo);

    boolean verifyNotify(Map<String, String> params);

    record TradeQueryResult(String tradeNo, String tradeStatus, BigDecimal totalAmount, String buyerId) {
    }
}
