package com.ocreate.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ocreate.common.result.Result;
import com.ocreate.entity.CreditPack;
import com.ocreate.entity.Plan;
import com.ocreate.mapper.CreditPackMapper;
import com.ocreate.mapper.PlanMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "公开接口")
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final PlanMapper planMapper;
    private final CreditPackMapper creditPackMapper;

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        return Result.ok(Map.of(
                "status", "UP",
                "service", "ocreate-server",
                "time", LocalDateTime.now().toString()));
    }

    @Operation(summary = "计划与价格")
    @GetMapping("/plans")
    public Result<List<Plan>> plans() {
        return Result.ok(planMapper.selectList(Wrappers.<Plan>lambdaQuery()
                .eq(Plan::getActive, 1)
                .orderByAsc(Plan::getSort)));
    }

    @Operation(summary = "点数充值包")
    @GetMapping("/credit-packs")
    public Result<List<CreditPack>> creditPacks() {
        return Result.ok(creditPackMapper.selectList(Wrappers.<CreditPack>lambdaQuery()
                .eq(CreditPack::getActive, 1)
                .orderByAsc(CreditPack::getSort)));
    }
}
