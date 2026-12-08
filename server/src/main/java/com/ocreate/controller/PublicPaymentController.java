package com.ocreate.controller;

import com.ocreate.common.result.Result;
import com.ocreate.service.PaymentService;
import com.ocreate.vo.PaymentConfigVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/public/payments")
@RequiredArgsConstructor
public class PublicPaymentController {

    private final PaymentService paymentService;

    @GetMapping("/config")
    public Result<PaymentConfigVO> config() {
        return Result.ok(paymentService.config());
    }

    @PostMapping(value = "/alipay/notify", produces = MediaType.TEXT_PLAIN_VALUE)
    public String alipayNotify(@RequestParam Map<String, String> params) {
        try {
            return paymentService.handleNotify(params);
        } catch (Exception exception) {
            log.error("支付宝回调处理异常", exception);
            return "failure";
        }
    }
}
