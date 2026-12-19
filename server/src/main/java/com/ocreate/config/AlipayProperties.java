package com.ocreate.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.payment.alipay")
public class AlipayProperties {

    private static final Pattern TIMEOUT_PATTERN = Pattern.compile("^([1-9]\\d*)(m|h|d)$");

    private boolean enabled;
    private String gateway = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private String appId;
    private String sellerId;
    private String privateKey;
    private String privateKeyPath;
    private String publicKey;
    private String publicKeyPath;
    private String notifyUrl;
    private String returnUrl;
    private String signType = "RSA2";
    private String timeoutExpress = "30m";
    private boolean sandbox = true;

    private volatile String loadedPrivateKey;
    private volatile String loadedPublicKey;
    private volatile String loadError;
    private volatile boolean loaded;

    public synchronized void loadKeys() {
        if (loaded) {
            return;
        }
        loaded = true;
        loadError = null;
        try {
            loadedPrivateKey = normalizeKey(readKey(privateKey, privateKeyPath));
            loadedPublicKey = normalizeKey(readKey(publicKey, publicKeyPath));
        } catch (Exception exception) {
            loadError = exception.getMessage();
            loadedPrivateKey = null;
            loadedPublicKey = null;
        }
    }

    public String privateKeyValue() {
        loadKeys();
        return loadedPrivateKey;
    }

    public String publicKeyValue() {
        loadKeys();
        return loadedPublicKey;
    }

    public boolean isConfigured() {
        loadKeys();
        return enabled
                && hasText(appId)
                && hasText(sellerId)
                && hasText(gateway)
                && hasText(loadedPrivateKey)
                && hasText(loadedPublicKey)
                && hasText(notifyUrl)
                && hasText(returnUrl)
                && timeoutMinutes() > 0
                && gatewayMatchesMode();
    }

    public String configurationError() {
        loadKeys();
        if (!enabled) {
            return "支付宝沙箱支付未启用，请设置 ALIPAY_ENABLED=true";
        }
        if (!hasText(appId)) {
            return "缺少 ALIPAY_APP_ID";
        }
        if (!hasText(sellerId)) {
            return "缺少 ALIPAY_SELLER_ID";
        }
        if (!hasText(loadedPrivateKey)) {
            return hasText(loadError) ? loadError : "缺少应用私钥 ALIPAY_PRIVATE_KEY_PATH";
        }
        if (!hasText(loadedPublicKey)) {
            return hasText(loadError) ? loadError : "缺少支付宝公钥 ALIPAY_PUBLIC_KEY_PATH";
        }
        if (!hasText(notifyUrl)) {
            return "缺少公网回调地址 ALIPAY_NOTIFY_URL";
        }
        if (!hasText(returnUrl)) {
            return "缺少支付完成跳转地址 ALIPAY_RETURN_URL";
        }
        if (timeoutMinutes() <= 0) {
            return "ALIPAY_TIMEOUT_EXPRESS 格式错误，示例：30m、1h、1d";
        }
        if (!gatewayMatchesMode()) {
            return sandbox ? "沙箱模式不能使用支付宝正式网关" : "正式模式不能使用支付宝沙箱网关";
        }
        return null;
    }

    /**
     * 支付宝 timeout_express 支持 m/h/d 三种单位；解析失败返回 -1，由配置校验拦截。
     */
    public int timeoutMinutes() {
        if (!hasText(timeoutExpress)) {
            return -1;
        }
        Matcher matcher = TIMEOUT_PATTERN.matcher(timeoutExpress.trim());
        if (!matcher.matches()) {
            return -1;
        }
        int amount;
        try {
            amount = Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException exception) {
            return -1;
        }
        int minutes = switch (matcher.group(2)) {
            case "m" -> amount;
            case "h" -> amount * 60;
            case "d" -> amount * 24 * 60;
            default -> -1;
        };
        if (minutes < 1 || minutes > 15 * 24 * 60) {
            return -1;
        }
        return minutes;
    }

    /**
     * 本地关单必须晚于支付宝侧超时，留出回调与查询缓冲时间。
     */
    public int localExpireMinutes() {
        return timeoutMinutes() + 2;
    }

    private boolean gatewayMatchesMode() {
        if (!hasText(gateway)) {
            return false;
        }
        boolean sandboxGateway = gateway.contains("alipaydev.com");
        boolean productionGateway = gateway.contains("openapi.alipay.com");
        if (sandbox) {
            return !productionGateway;
        }
        return !sandboxGateway;
    }

    private String readKey(String inline, String path) throws Exception {
        if (hasText(inline)) {
            return inline;
        }
        if (!hasText(path)) {
            return null;
        }
        Path file = Path.of(path);
        if (!Files.exists(file)) {
            throw new IllegalStateException("密钥文件不存在: " + path);
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private String normalizeKey(String value) {
        if (!hasText(value)) {
            return null;
        }
        return value
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
