package com.ocreate.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlipayPropertiesTest {

    private AlipayProperties properties;

    @BeforeEach
    void setUp() {
        properties = new AlipayProperties();
        properties.setEnabled(true);
        properties.setAppId("APP-1");
        properties.setSellerId("SELLER-1");
        properties.setPrivateKey("MIIE-private-key");
        properties.setPublicKey("MIIB-public-key");
        properties.setNotifyUrl("https://example.com/api/public/payments/alipay/notify");
        properties.setReturnUrl("http://localhost:5174/pricing/result");
    }

    @Test
    void completeConfigIsReady() {
        assertTrue(properties.isConfigured());
        assertNull(properties.configurationError());
    }

    @Test
    void sellerIdIsRequired() {
        properties.setSellerId(null);
        assertFalse(properties.isConfigured());
        assertEquals("缺少 ALIPAY_SELLER_ID", properties.configurationError());
    }

    @Test
    void returnUrlIsRequired() {
        properties.setReturnUrl("");
        assertFalse(properties.isConfigured());
        assertEquals("缺少支付完成跳转地址 ALIPAY_RETURN_URL", properties.configurationError());
    }

    @Test
    void timeoutExpressIsParsedAndLocalExpireAddsBuffer() {
        properties.setTimeoutExpress("30m");
        assertEquals(30, properties.timeoutMinutes());
        assertEquals(32, properties.localExpireMinutes());

        properties.setTimeoutExpress("2h");
        assertEquals(120, properties.timeoutMinutes());

        properties.setTimeoutExpress("1d");
        assertEquals(1440, properties.timeoutMinutes());
    }

    @Test
    void invalidTimeoutExpressFailsConfiguration() {
        properties.setTimeoutExpress("30minutes");
        assertEquals(-1, properties.timeoutMinutes());
        assertFalse(properties.isConfigured());
        assertEquals("ALIPAY_TIMEOUT_EXPRESS 格式错误，示例：30m、1h、1d", properties.configurationError());
    }

    @Test
    void sandboxModeRejectsProductionGateway() {
        properties.setSandbox(true);
        properties.setGateway("https://openapi.alipay.com/gateway.do");
        assertFalse(properties.isConfigured());
        assertEquals("沙箱模式不能使用支付宝正式网关", properties.configurationError());
    }

    @Test
    void productionModeRejectsSandboxGateway() {
        properties.setSandbox(false);
        properties.setGateway("https://openapi-sandbox.dl.alipaydev.com/gateway.do");
        assertFalse(properties.isConfigured());
        assertEquals("正式模式不能使用支付宝沙箱网关", properties.configurationError());
    }
}
