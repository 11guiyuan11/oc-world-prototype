package com.ocreate.payment;

import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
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
            if (response == null || !response.isSuccess()) {
                if (response != null && "ACQ.TRADE_NOT_EXIST".equals(response.getSubCode())) {
                    return null;
                }
                log.warn("支付宝查询失败 orderNo={}, code={}, subCode={}",
                        orderNo, response == null ? null : response.getCode(),
                        response == null ? null : response.getSubCode());
                return null;
            }
            return new TradeQueryResult(
                    response.getTradeNo(),
                    response.getTradeStatus(),
                    response.getTotalAmount() == null ? null : new BigDecimal(response.getTotalAmount()),
                    response.getBuyerUserId()
            );
        } catch (Exception exception) {
            log.warn("支付宝查询异常 orderNo={}", orderNo, exception);
            return null;
        }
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
