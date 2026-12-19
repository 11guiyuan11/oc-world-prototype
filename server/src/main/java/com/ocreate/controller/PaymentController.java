package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.common.util.UserContext;
import com.ocreate.dto.CreateOrderRequest;
import com.ocreate.service.PaymentService;
import com.ocreate.vo.OrderCreateVO;
import com.ocreate.vo.OrderListItemVO;
import com.ocreate.vo.OrderStatusVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders")
    public Result<OrderCreateVO> create(@Valid @RequestBody CreateOrderRequest request,
                                        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return Result.ok(paymentService.createOrder(UserContext.getUserId(), request, idempotencyKey));
    }

    @GetMapping("/orders/{orderNo}")
    public Result<OrderStatusVO> status(@PathVariable String orderNo) {
        return Result.ok(paymentService.status(UserContext.getUserId(), orderNo));
    }

    @PostMapping("/orders/{orderNo}/pay")
    public Result<OrderCreateVO> resumePay(@PathVariable String orderNo) {
        return Result.ok(paymentService.resumePay(UserContext.getUserId(), orderNo));
    }

    @GetMapping("/orders")
    public Result<PageResult<OrderListItemVO>> list(@RequestParam(defaultValue = "1") long current,
                                                    @RequestParam(defaultValue = "20") long size) {
        return Result.ok(paymentService.list(UserContext.getUserId(), current, size));
    }
}
