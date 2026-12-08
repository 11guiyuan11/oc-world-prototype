package com.ocreate.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.result.Result;
import com.ocreate.entity.Character;
import com.ocreate.entity.SysUser;
import com.ocreate.entity.World;
import com.ocreate.mapper.CharacterMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.mapper.WorldMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@Tag(name = "管理端-看板")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final SysUserMapper userMapper;
    private final WorldMapper worldMapper;
    private final CharacterMapper characterMapper;

    @Operation(summary = "看板统计")
    @GetMapping
    public Result<Map<String, Object>> dashboard() {
        long userCount = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery());
        long worldCount = worldMapper.selectCount(Wrappers.<World>lambdaQuery());
        long characterCount = characterMapper.selectCount(Wrappers.<Character>lambdaQuery());
        long bannedCount = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getStatus, 0));
        long todayUsers = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .ge(SysUser::getCreateTime, LocalDate.now().atStartOfDay()));
        return Result.ok(Map.of(
                "userCount", userCount,
                "worldCount", worldCount,
                "characterCount", characterCount,
                "bannedCount", bannedCount,
                "todayUsers", todayUsers));
    }
}
