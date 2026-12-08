package com.ocreate.controller;

import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.Result;
import com.ocreate.dto.ChangePasswordRequest;
import com.ocreate.dto.LoginRequest;
import com.ocreate.dto.RefreshRequest;
import com.ocreate.dto.RegisterRequest;
import com.ocreate.service.AuthService;
import com.ocreate.vo.LoginVO;
import com.ocreate.vo.TokenVO;
import com.ocreate.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(authService.register(request));
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request, false));
    }

    @Operation(summary = "管理员登录")
    @PostMapping("/admin/login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request, true));
    }

    @Operation(summary = "刷新令牌")
    @PostMapping("/refresh")
    public Result<TokenVO> refresh(@Valid @RequestBody RefreshRequest request) {
        return Result.ok(authService.refresh(request.getRefreshToken()));
    }

    @Operation(summary = "退出当前会话")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestBody(required = false) RefreshRequest request) {
        if (request != null) {
            authService.logout(request.getRefreshToken());
        }
        return Result.ok();
    }

    @Operation(summary = "退出全部设备")
    @PostMapping("/logout-all")
    public Result<Void> logoutAll(
            @RequestAttribute(value = "userId", required = false) Long userId) {
        authService.logoutAll(requireLogin(userId));
        return Result.ok();
    }

    @Operation(summary = "当前用户")
    @GetMapping("/me")
    public Result<UserVO> me(
            @RequestAttribute(value = "userId", required = false) Long userId) {
        return Result.ok(authService.me(requireLogin(userId)));
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(
            @RequestAttribute(value = "userId", required = false) Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(requireLogin(userId), request);
        return Result.ok();
    }

    private Long requireLogin(Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "AUTH_1004", "登录已过期，请重新登录");
        }
        return userId;
    }
}
