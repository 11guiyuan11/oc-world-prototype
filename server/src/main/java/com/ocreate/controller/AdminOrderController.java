package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.dto.RefundRequest;
import com.ocreate.service.AdminOrderService;
import com.ocreate.vo.AdminOrderDetailVO;
import com.ocreate.vo.AdminOrderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    @GetMapping
    public Result<PageResult<AdminOrderVO>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.ok(adminOrderService.list(current, size, status, keyword));
    }

    @GetMapping("/{orderNo}")
    public Result<AdminOrderDetailVO> detail(@PathVariable String orderNo) {
        return Result.ok(adminOrderService.detail(orderNo));
    }

    @PostMapping("/{orderNo}/sync")
    public Result<AdminOrderDetailVO> sync(@PathVariable String orderNo) {
        return Result.ok(adminOrderService.sync(orderNo));
    }

    @PostMapping("/{orderNo}/refund")
    public Result<AdminOrderDetailVO> refund(@RequestAttribute("userId") Long adminId,
                                             @PathVariable String orderNo,
                                             @Valid @RequestBody RefundRequest request) {
        return Result.ok(adminOrderService.refund(orderNo, request.getReason(), adminId));
    }
}
