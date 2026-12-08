package com.ocreate.controller;

import com.ocreate.common.result.PageResult;
import com.ocreate.common.result.Result;
import com.ocreate.dto.GrantCreditsRequest;
import com.ocreate.dto.ResetPasswordRequest;
import com.ocreate.dto.StatusRequest;
import com.ocreate.service.AdminUserService;
import com.ocreate.vo.AdminUserDetailVO;
import com.ocreate.vo.AdminUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-用户")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "用户分页")
    @GetMapping
    public Result<PageResult<AdminUserVO>> page(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminUserService.page(keyword, role, status, current, size));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    public Result<AdminUserDetailVO> detail(@PathVariable Long id) {
        return Result.ok(adminUserService.detail(id));
    }

    @Operation(summary = "封禁/解封用户")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@RequestAttribute("userId") Long adminId,
                                     @PathVariable Long id,
                                     @Valid @RequestBody StatusRequest request) {
        adminUserService.updateStatus(adminId, id, request.getStatus());
        return Result.ok();
    }

    @Operation(summary = "赠送买断")
    @PutMapping("/{id}/grant-lifetime")
    public Result<Void> grantLifetime(@PathVariable Long id) {
        adminUserService.grantLifetime(id);
        return Result.ok();
    }

    @Operation(summary = "赠送点数")
    @PutMapping("/{id}/credits")
    public Result<Void> grantCredits(@PathVariable Long id,
                                     @Valid @RequestBody GrantCreditsRequest request) {
        adminUserService.grantCredits(id, request.getPoints(), request.getRemark());
        return Result.ok();
    }

    @Operation(summary = "重置用户密码")
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id,
                                      @Valid @RequestBody ResetPasswordRequest request) {
        adminUserService.resetPassword(id, request.getNewPassword());
        return Result.ok();
    }
}
