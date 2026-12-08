package com.ocreate.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.util.JwtUtil;
import com.ocreate.dto.ChangePasswordRequest;
import com.ocreate.dto.LoginRequest;
import com.ocreate.dto.RegisterRequest;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.SysUserToken;
import com.ocreate.entity.Workspace;
import com.ocreate.entity.WorkspaceMember;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.SysUserTokenMapper;
import com.ocreate.mapper.WorkspaceMapper;
import com.ocreate.mapper.WorkspaceMemberMapper;
import com.ocreate.service.AuthService;
import com.ocreate.service.CreditService;
import com.ocreate.vo.LoginVO;
import com.ocreate.vo.TokenVO;
import com.ocreate.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private final SysUserMapper userMapper;
    private final SysUserTokenMapper tokenMapper;
    private final WorkspaceMapper workspaceMapper;
    private final WorkspaceMemberMapper workspaceMemberMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CreditService creditService;

    @Value("${app.jwt.access-expire-seconds}")
    private long accessExpireSeconds;

    @Value("${app.jwt.refresh-expire-seconds}")
    private long refreshExpireSeconds;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        String phone = normalizePhone(request.getPhone());
        if (email == null && phone == null) {
            throw new BusinessException(400, "AUTH_1010", "请输入邮箱或手机号");
        }
        if (email != null && phone != null) {
            throw new BusinessException(400, "AUTH_1011", "邮箱和手机号只能选择一个注册");
        }
        if (email != null) {
            Long exists = userMapper.selectCount(
                    Wrappers.<SysUser>lambdaQuery().eq(SysUser::getEmail, email));
            if (exists != null && exists > 0) {
                throw new BusinessException(409, "AUTH_1008", "该邮箱已注册");
            }
        }
        if (phone != null) {
            Long exists = userMapper.selectCount(
                    Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, phone));
            if (exists != null && exists > 0) {
                throw new BusinessException(409, "AUTH_1012", "该手机号已注册");
            }
        }

        SysUser user = new SysUser();
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname().trim());
        user.setThemeColor("#7c3aed");
        user.setRole("USER");
        user.setStatus(1);
        user.setMfaEnabled(0);
        user.setTokenVersion(0);
        user.setFailedAttempts(0);
        userMapper.insert(user);

        createPersonalWorkspace(user);
        creditService.getOrCreate(user.getId());
        return issueLogin(user);
    }

    @Override
    public LoginVO login(LoginRequest request, boolean admin) {
        String raw = StringUtils.hasText(request.getAccount())
                ? request.getAccount()
                : request.getEmail();
        if (!StringUtils.hasText(raw)) {
            throw new BusinessException(400, "AUTH_1010", "请输入邮箱或手机号");
        }
        SysUser user;
        String phone = normalizePhone(raw);
        if (phone != null && PHONE_PATTERN.matcher(phone).matches()) {
            user = userMapper.selectOne(
                    Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, phone));
        } else {
            String email = normalizeEmail(raw);
            user = userMapper.selectOne(
                    Wrappers.<SysUser>lambdaQuery().eq(SysUser::getEmail, email));
        }
        if (user == null) {
            throw new BusinessException(401, "AUTH_1001", "邮箱/手机号或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(403, "AUTH_1007", "账号已被禁用");
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException(423, "AUTH_1006", "登录失败次数过多，请 15 分钟后再试");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            recordLoginFailure(user);
            throw new BusinessException(401, "AUTH_1001", "邮箱/手机号或密码错误");
        }
        if (admin && !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "PERM_2002", "该账号不是管理员");
        }
        if (!admin && !"USER".equals(user.getRole())) {
            throw new BusinessException(403, "PERM_2002", "请使用管理端登录入口");
        }

        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getFailedAttempts, 0)
                .set(SysUser::getLockedUntil, null)
                .set(SysUser::getLastLoginTime, LocalDateTime.now()));

        return issueLogin(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVO refresh(String refreshToken) {
        SysUserToken stored = findValidToken(refreshToken);
        SysUser user = userMapper.selectById(stored.getUserId());
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(401, "AUTH_1004", "登录已过期，请重新登录");
        }

        stored.setRevoked(1);
        tokenMapper.updateById(stored);

        String newRefresh = generateRefreshToken();
        insertRefreshToken(user.getId(), newRefresh);
        String access = jwtUtil.generateAccessToken(
                user.getId(), user.getRole(), user.getTokenVersion() == null ? 0 : user.getTokenVersion());
        return new TokenVO(access, newRefresh, accessExpireSeconds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        SysUserToken stored = tokenMapper.selectOne(Wrappers.<SysUserToken>lambdaQuery()
                .eq(SysUserToken::getTokenHash, sha256(refreshToken))
                .eq(SysUserToken::getRevoked, 0));
        if (stored != null) {
            stored.setRevoked(1);
            tokenMapper.updateById(stored);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logoutAll(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        int nextVersion = (user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1;
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getTokenVersion, nextVersion));
        tokenMapper.update(null, Wrappers.<SysUserToken>lambdaUpdate()
                .eq(SysUserToken::getUserId, userId)
                .set(SysUserToken::getRevoked, 1));
    }

    @Override
    public UserVO me(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        return UserVO.from(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "DATA_6002", "用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "AUTH_1009", "原密码不正确");
        }
        int nextVersion = (user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1;
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPassword, passwordEncoder.encode(request.getNewPassword()))
                .set(SysUser::getTokenVersion, nextVersion));
        tokenMapper.update(null, Wrappers.<SysUserToken>lambdaUpdate()
                .eq(SysUserToken::getUserId, userId)
                .set(SysUserToken::getRevoked, 1));
    }

    private void createPersonalWorkspace(SysUser user) {
        Workspace workspace = new Workspace();
        workspace.setType("PERSONAL");
        workspace.setOwnerUserId(user.getId());
        workspace.setName(user.getNickname() + "的工作区");
        workspace.setPlanCode("FREE");
        workspace.setStorageUsed(0L);
        workspace.setStorageLimit(524288000L);
        workspaceMapper.insert(workspace);

        WorkspaceMember member = new WorkspaceMember();
        member.setWorkspaceId(workspace.getId());
        member.setUserId(user.getId());
        member.setRole("OWNER");
        workspaceMemberMapper.insert(member);
    }

    private LoginVO issueLogin(SysUser user) {
        String access = jwtUtil.generateAccessToken(
                user.getId(), user.getRole(), user.getTokenVersion() == null ? 0 : user.getTokenVersion());
        String refresh = generateRefreshToken();
        insertRefreshToken(user.getId(), refresh);
        return new LoginVO(access, refresh, accessExpireSeconds, UserVO.from(user));
    }

    private void insertRefreshToken(Long userId, String rawToken) {
        SysUserToken token = new SysUserToken();
        token.setUserId(userId);
        token.setTokenHash(sha256(rawToken));
        token.setExpiresAt(LocalDateTime.now().plusSeconds(refreshExpireSeconds));
        token.setRevoked(0);
        tokenMapper.insert(token);
    }

    private SysUserToken findValidToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BusinessException(401, "AUTH_1005", "刷新令牌无效或已过期");
        }
        SysUserToken stored = tokenMapper.selectOne(Wrappers.<SysUserToken>lambdaQuery()
                .eq(SysUserToken::getTokenHash, sha256(rawToken))
                .eq(SysUserToken::getRevoked, 0)
                .gt(SysUserToken::getExpiresAt, LocalDateTime.now()));
        if (stored == null) {
            throw new BusinessException(401, "AUTH_1005", "刷新令牌无效或已过期");
        }
        return stored;
    }

    private void recordLoginFailure(SysUser user) {
        int attempts = user.getFailedAttempts() == null ? 0 : user.getFailedAttempts();
        attempts++;
        var update = Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getFailedAttempts, attempts);
        if (attempts >= 5) {
            update.set(SysUser::getLockedUntil, LocalDateTime.now().plusMinutes(15));
        }
        userMapper.update(null, update);
    }

    private String generateRefreshToken() {
        return UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
    }

    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return null;
        }
        String value = phone.replaceAll("[\\s-]", "");
        if (value.startsWith("+86")) {
            value = value.substring(3);
        }
        if (value.startsWith("86") && value.length() == 13) {
            value = value.substring(2);
        }
        return value;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
