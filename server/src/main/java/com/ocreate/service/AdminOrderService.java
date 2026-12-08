package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ocreate.common.result.PageResult;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.SysUser;
import com.ocreate.mapper.PayOrderMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.vo.AdminOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final PayOrderMapper orderMapper;
    private final SysUserMapper userMapper;

    public PageResult<AdminOrderVO> list(long current, long size, String status, String keyword) {
        Page<PayOrder> page = new Page<>(Math.max(current, 1), Math.min(Math.max(size, 1), 100));
        String normalizedStatus = StringUtils.hasText(status) ? status.trim().toUpperCase() : null;
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;

        List<Long> userIds = Collections.emptyList();
        if (normalizedKeyword != null) {
            userIds = userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                            .like(SysUser::getEmail, normalizedKeyword)
                            .or()
                            .like(SysUser::getNickname, normalizedKeyword)
                            .last("LIMIT 100"))
                    .stream()
                    .map(SysUser::getId)
                    .toList();
        }
        final List<Long> matchedUserIds = userIds;
        Page<PayOrder> result = orderMapper.selectPage(page, Wrappers.<PayOrder>lambdaQuery()
                .eq(normalizedStatus != null, PayOrder::getStatus, normalizedStatus)
                .and(normalizedKeyword != null, wrapper -> {
                    wrapper.like(PayOrder::getOrderNo, normalizedKeyword)
                            .or()
                            .like(PayOrder::getItemName, normalizedKeyword);
                    if (!matchedUserIds.isEmpty()) {
                        wrapper.or().in(PayOrder::getUserId, matchedUserIds);
                    }
                })
                .orderByDesc(PayOrder::getId));

        List<Long> ids = result.getRecords().stream().map(PayOrder::getUserId).distinct().toList();
        Map<Long, SysUser> users = ids.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        return PageResult.of(result.convert(order -> toVO(order, users.get(order.getUserId()))));
    }

    private AdminOrderVO toVO(PayOrder order, SysUser user) {
        AdminOrderVO vo = new AdminOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setUserEmail(user == null ? null : user.getEmail());
        vo.setUserNickname(user == null ? null : user.getNickname());
        vo.setItemType(order.getItemType());
        vo.setItemCode(order.getItemCode());
        vo.setItemName(order.getItemName());
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusText(statusText(order.getStatus()));
        vo.setChannel(order.getChannel());
        vo.setChannelTxnId(order.getChannelTxnId());
        vo.setPayTime(order.getPayTime());
        vo.setFulfillTime(order.getFulfillTime());
        vo.setExpireTime(order.getExpireTime());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }

    private String statusText(String status) {
        return switch (status == null ? "" : status) {
            case "PENDING" -> "待支付";
            case "FULFILLED" -> "已到账";
            case "CLOSED" -> "已关闭";
            case "REFUNDED" -> "已退款";
            default -> status;
        };
    }
}
