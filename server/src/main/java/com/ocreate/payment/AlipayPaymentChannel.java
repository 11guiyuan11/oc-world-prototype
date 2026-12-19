package com.ocreate.payment;

import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeCloseModel;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeCloseResponse;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.config.AlipayProperties;
import com.ocreate.entity.PayOrder;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlipayPaymentChannel implements PaymentChannel {

    private final AlipayProperties properties;

    private volatile AlipayClient client;

    @PostConstruct
    public void init() {
        if (!properties.isConfigured()) {
            log.info("支付宝沙箱支付未配置: {}", properties.configurationError());
            return;
        }
        client = new DefaultAlipayClient(
                properties.getGateway(),
                properties.getAppId(),
                properties.privateKeyValue(),
                "json",
                "UTF-8",
                properties.publicKeyValue(),
                properties.getSignType()
        );
        log.info("支付宝支付已配置，网关={}, sandbox={}", properties.getGateway(), properties.isSandbox());
    }

    @Override
    public String code() {
        return "ALIPAY";
    }

    @Override
    public boolean configured() {
        return properties.isConfigured() && client != null;
    }

    @Override
    public String configurationError() {
        if (!properties.isConfigured()) {
            return properties.configurationError();
        }
        return client == null ? "支付宝客户端初始化失败" : null;
    }

    @Override
    public String createPagePay(PayOrder order) {
        requireConfigured();
        try {
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(properties.getNotifyUrl());
            request.setReturnUrl(properties.getReturnUrl());

            AlipayTradePagePayModel model = new AlipayTradePagePayModel();
            model.setOutTradeNo(order.getOrderNo());
            model.setTotalAmount(order.getAmount().toPlainString());
            model.setSubject(order.getItemName());
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            model.setTimeoutExpress(properties.getTimeoutExpress());
            request.setBizModel(model);

            AlipayTradePagePayResponse response = client.pageExecute(request);
            if (response == null || !response.isSuccess() || response.getBody() == null) {
                log.warn("支付宝下单失败 orderNo={}, code={}, msg={}",
                        order.getOrderNo(), response == null ? null : response.getCode(),
                        response == null ? null : response.getSubMsg());
                throw new BusinessException(502, "PAY_5002", "支付宝下单失败，请稍后重试");
            }
            return response.getBody();
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("支付宝下单异常 orderNo={}", order.getOrderNo(), exception);
            throw new BusinessException(502, "PAY_5002", "支付宝下单失败，请稍后重试");
        }
    }

    @Override
    public TradeQueryResult query(String orderNo) {
        requireConfigured();
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();
            model.setOutTradeNo(orderNo);
            request.setBizModel(model);

            AlipayTradeQueryResponse response = client.execute(request);
            if (response == null) {
                return new TradeQueryResult(TradeQueryState.ERROR, null, null, null, null);
            }
            if (!response.isSuccess()) {
                if ("ACQ.TRADE_NOT_EXIST".equals(response.getSubCode())) {
                    return new TradeQueryResult(TradeQueryState.NOT_EXIST, null, null, null, null);
                }
                log.warn("支付宝查询失败 orderNo={}, code={}, subCode={}, subMsg={}",
                        orderNo, response.getCode(), response.getSubCode(), response.getSubMsg());
                return new TradeQueryResult(TradeQueryState.ERROR, null, null, null, null);
            }
            String tradeStatus = response.getTradeStatus();
            TradeQueryState state;
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                state = TradeQueryState.PAID;
            } else if ("WAIT_BUYER_PAY".equals(tradeStatus)) {
                state = TradeQueryState.WAIT_PAY;
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                state = TradeQueryState.CLOSED;
            } else {
                log.warn("支付宝查询返回未知交易状态 orderNo={}, tradeStatus={}", orderNo, tradeStatus);
                state = TradeQueryState.ERROR;
            }
            return new TradeQueryResult(
                    state,
                    response.getTradeNo(),
                    tradeStatus,
                    response.getTotalAmount() == null ? null : new BigDecimal(response.getTotalAmount()),
                    response.getBuyerUserId()
            );
        } catch (Exception exception) {
            log.warn("支付宝查询异常 orderNo={}", orderNo, exception);
            return new TradeQueryResult(TradeQueryState.ERROR, null, null, null, null);
        }
    }

    @Override
    public CloseResult close(String orderNo) {
        requireConfigured();
        try {
            AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
            AlipayTradeCloseModel model = new AlipayTradeCloseModel();
            model.setOutTradeNo(orderNo);
            request.setBizModel(model);

            AlipayTradeCloseResponse response = client.execute(request);
            if (response != null && response.isSuccess()) {
                return new CloseResult(CloseState.CLOSED, "交易已关闭");
            }
            if (response != null && "ACQ.TRADE_NOT_EXIST".equals(response.getSubCode())) {
                return new CloseResult(CloseState.NOT_EXIST, "支付宝交易不存在");
            }
            log.warn("支付宝关闭交易失败 orderNo={}, code={}, subCode={}, subMsg={}",
                    orderNo, response == null ? null : response.getCode(),
                    response == null ? null : response.getSubCode(),
                    response == null ? null : response.getSubMsg());
            return new CloseResult(CloseState.ERROR,
                    response == null ? "支付宝无响应" : firstNonBlank(response.getSubMsg(), response.getMsg(), "关闭失败"));
        } catch (Exception exception) {
            log.warn("支付宝关闭交易异常 orderNo={}", orderNo, exception);
            return new CloseResult(CloseState.ERROR, "关闭交易异常");
        }
    }

    @Override
    public RefundResult refund(String orderNo, String refundNo, BigDecimal amount, String reason) {
        requireConfigured();
        try {
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            AlipayTradeRefundModel model = new AlipayTradeRefundModel();
            model.setOutTradeNo(orderNo);
            model.setRefundAmount(amount.toPlainString());
            model.setOutRequestNo(refundNo);
            model.setRefundReason(reason == null || reason.isBlank() ? "重复支付退款" : reason);
            request.setBizModel(model);

            AlipayTradeRefundResponse response = client.execute(request);
            if (response != null && response.isSuccess()) {
                return new RefundResult(true, "退款成功");
            }
            log.warn("支付宝退款失败 orderNo={}, refundNo={}, code={}, subCode={}, subMsg={}",
                    orderNo, refundNo, response == null ? null : response.getCode(),
                    response == null ? null : response.getSubCode(),
                    response == null ? null : response.getSubMsg());
            return new RefundResult(false,
                    response == null ? "支付宝无响应" : firstNonBlank(response.getSubMsg(), response.getMsg(), "退款失败"));
        } catch (Exception exception) {
            log.warn("支付宝退款异常 orderNo={}, refundNo={}", orderNo, refundNo, exception);
            return new RefundResult(false, "退款请求异常");
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    @Override
    public boolean verifyNotify(Map<String, String> params) {
        if (!configured() || params == null || params.isEmpty()) {
            return false;
        }
        try {
            return AlipaySignature.rsaCheckV1(
                    params,
                    properties.publicKeyValue(),
                    "UTF-8",
                    properties.getSignType()
            );
        } catch (Exception exception) {
            log.warn("支付宝回调验签失败", exception);
            return false;
        }
    }

    private void requireConfigured() {
        if (!configured()) {
            throw new BusinessException(503, "PAY_5001",
                    configurationError() == null ? "支付宝沙箱支付未配置" : configurationError());
        }
    }
}
