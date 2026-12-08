package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.dto.ProfileUpdateRequest;
import com.ocreate.service.AccountService;
import com.ocreate.service.CreditService;
import com.ocreate.vo.AccountVO;
import com.ocreate.vo.CreditLedgerVO;
import com.ocreate.vo.CreditVO;
import com.ocreate.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "账户")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final CreditService creditService;

    @Operation(summary = "账户概览")
    @GetMapping("/account")
    public Result<AccountVO> account(@RequestAttribute("userId") Long userId) {
        return Result.ok(accountService.account(userId));
    }

    @Operation(summary = "修改资料")
    @PutMapping("/account")
    public Result<UserVO> updateProfile(@RequestAttribute("userId") Long userId,
                                        @Valid @RequestBody ProfileUpdateRequest request) {
        return Result.ok(accountService.updateProfile(userId, request));
    }

    @Operation(summary = "点数余额")
    @GetMapping("/credits")
    public Result<CreditVO> credits(@RequestAttribute("userId") Long userId) {
        return Result.ok(creditService.balance(userId));
    }

    @Operation(summary = "点数流水")
    @GetMapping("/credits/ledger")
    public Result<PageResult<CreditLedgerVO>> ledger(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(creditService.ledger(userId, current, size));
    }
}
