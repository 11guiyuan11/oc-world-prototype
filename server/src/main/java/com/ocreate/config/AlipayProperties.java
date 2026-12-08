package com.ocreate.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.payment.alipay")
public class AlipayProperties {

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
                && hasText(gateway)
                && hasText(loadedPrivateKey)
                && hasText(loadedPublicKey)
                && hasText(notifyUrl);
    }

    public String configurationError() {
        loadKeys();
        if (!enabled) {
            return "支付宝沙箱支付未启用，请设置 ALIPAY_ENABLED=true";
        }
        if (!hasText(appId)) {
            return "缺少 ALIPAY_APP_ID";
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
        return null;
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
