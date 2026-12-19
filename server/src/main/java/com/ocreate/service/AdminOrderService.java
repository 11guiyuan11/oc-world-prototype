package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.PayOrderItem;
import com.ocreate.entity.PayOrderStatusLog;
import com.ocreate.entity.PayPayment;
import com.ocreate.entity.PayRefund;
import com.ocreate.entity.SysUser;
import com.ocreate.mapper.PayOrderItemMapper;
import com.ocreate.mapper.PayOrderMapper;
import com.ocreate.mapper.PayOrderStatusLogMapper;
import com.ocreate.mapper.PayPaymentMapper;
import com.ocreate.mapper.PayRefundMapper;
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.payment.PaymentChannel;
import com.ocreate.vo.AdminOrderDetailVO;
import com.ocreate.vo.AdminOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final PayOrderMapper orderMapper;
    private final PayOrderItemMapper orderItemMapper;
    private final PayPaymentMapper paymentMapper;
    private final PayOrderStatusLogMapper statusLogMapper;
    private final PayRefundMapper refundMapper;
    private final SysUserMapper userMapper;
    private final PaymentChannel paymentChannel;
    private final PaymentService paymentService;

    public PageResult<AdminOrderVO> list(long current, long size, String status, String keyword) {
        Page<PayOrder> page = new Page<>(Math.max(current, 1), Math.min(Math.max(size, 1), 100));
        String normalizedStatus = StringUtils.hasText(status) ? status.trim().toUpperCase() : null;
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;

        List<Long> userIds = Collections.emptyList();
        if (normalizedKeyword != null) {
            userIds = userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                            .like(SysUser::getEmail, normalizedKeyword)
                            .or()
                            .like(SysUser::getNickname, normalizedKeyword))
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

    public AdminOrderDetailVO detail(String orderNo) {
        PayOrder order = requireOrder(orderNo);
        return buildDetail(order);
    }

    /**
     * 管理端手动同步：主动查询支付宝，补履约/关单；用于回调丢失或异常订单排查。
     */
    public AdminOrderDetailVO sync(String orderNo) {
        paymentService.reconcileOrderForAdmin(orderNo);
        return detail(orderNo);
    }

    /**
     * 重复支付退款。当前只允许对 DUPLICATE（未发放权益的重复买断单）退款，避免误退已到账商品。
     * 退款成功后订单变为 REFUNDED，支付流水标记 REFUNDED，并写入 oc_refund 与状态日志。
     */
    @Transactional(rollbackFor = Exception.class, noRollbackFor = BusinessException.class)
    public AdminOrderDetailVO refund(String orderNo, String reason, Long operatorId) {
        PayOrder order = orderMapper.selectByOrderNoForUpdate(orderNo);
        if (order == null) {
            throw new BusinessException(404, "PAY_4004", "订单不存在");
        }
        if ("REFUNDED".equals(order.getStatus())) {
            return buildDetail(order);
        }
        if (!"DUPLICATE".equals(order.getStatus())) {
            throw new BusinessException(400, "PAY_4020", "仅重复支付订单支持此退款操作");
        }
        if (!paymentChannel.configured()) {
            throw new BusinessException(503, "PAY_5001", paymentChannel.configurationError());
        }

        PayPayment payment = paymentMapper.selectOne(Wrappers.<PayPayment>lambdaQuery()
                .eq(PayPayment::getOrderId, order.getId())
                .orderByDesc(PayPayment::getId)
                .last("LIMIT 1"));
        if (payment == null) {
            throw new BusinessException(409, "PAY_4021", "未找到支付流水，无法退款");
        }
        String refundReason = StringUtils.hasText(reason) ? reason.trim() : "重复支付退款";
        PayRefund refund = refundMapper.selectOne(Wrappers.<PayRefund>lambdaQuery()
                .eq(PayRefund::getOrderId, order.getId())
                .orderByDesc(PayRefund::getId)
                .last("LIMIT 1"));
        if (refund != null && "SUCCESS".equals(refund.getStatus())) {
            markRefunded(order, payment, refund, operatorId, refundReason, false);
            return buildDetail(orderMapper.selectByOrderNo(orderNo));
        }
        if (refund == null) {
            refund = new PayRefund();
            refund.setRefundNo("RF" + orderNo);
            refund.setOrderId(order.getId());
            refund.setPaymentId(payment.getId());
            refund.setAmount(order.getAmount());
            refund.setReason(refundReason);
            refund.setStatus("PENDING");
            refund.setOperatorId(operatorId);
            refundMapper.insert(refund);
        } else {
            refund.setReason(refundReason);
            refund.setStatus("PENDING");
            refund.setOperatorId(operatorId);
            refundMapper.updateById(refund);
        }

        PaymentChannel.RefundResult result = paymentChannel.refund(
                orderNo, refund.getRefundNo(), order.getAmount(), refundReason);
        if (result == null || !result.success()) {
            refund.setStatus("FAILED");
            refund.setRawResponse(result == null ? "支付宝无响应" : result.message());
            refundMapper.updateById(refund);
            throw new BusinessException(502, "PAY_4022",
                    "支付宝退款失败：" + (result == null ? "无响应" : result.message()));
        }
        refund.setStatus("SUCCESS");
        refund.setRawResponse(result.message());
        refundMapper.updateById(refund);
        markRefunded(order, payment, refund, operatorId, refundReason, true);
        log.info("重复支付退款完成 orderNo={}, refundNo={}, operatorId={}", orderNo, refund.getRefundNo(), operatorId);
        return buildDetail(orderMapper.selectByOrderNo(orderNo));
    }

    private void markRefunded(PayOrder order, PayPayment payment, PayRefund refund,
                              Long operatorId, String reason, boolean writeLog) {
        String fromStatus = order.getStatus();
        if (!"REFUNDED".equals(fromStatus)) {
            order.setStatus("REFUNDED");
            orderMapper.updateById(order);
        }
        if (!"REFUNDED".equals(payment.getStatus())) {
            payment.setStatus("REFUNDED");
            paymentMapper.updateById(payment);
        }
        if (writeLog) {
            PayOrderStatusLog log = new PayOrderStatusLog();
            log.setOrderId(order.getId());
            log.setFromStatus(fromStatus);
            log.setToStatus("REFUNDED");
            log.setOperatorType("ADMIN");
            log.setOperatorId(operatorId);
            log.setRemark("重复支付退款：" + reason);
            statusLogMapper.insert(log);
        }
    }

    private AdminOrderDetailVO buildDetail(PayOrder order) {
        AdminOrderDetailVO detail = new AdminOrderDetailVO();
        SysUser user = userMapper.selectById(order.getUserId());
        detail.setOrder(toVO(order, user));
        detail.setItem(orderItemMapper.selectOne(Wrappers.<PayOrderItem>lambdaQuery()
                .eq(PayOrderItem::getOrderId, order.getId())
                .last("LIMIT 1")));
        detail.setPayments(paymentMapper.selectList(Wrappers.<PayPayment>lambdaQuery()
                .eq(PayPayment::getOrderId, order.getId())
                .orderByAsc(PayPayment::getId)));
        detail.setStatusLogs(statusLogMapper.selectList(Wrappers.<PayOrderStatusLog>lambdaQuery()
                .eq(PayOrderStatusLog::getOrderId, order.getId())
                .orderByAsc(PayOrderStatusLog::getId)));
        detail.setRefunds(refundMapper.selectList(Wrappers.<PayRefund>lambdaQuery()
                .eq(PayRefund::getOrderId, order.getId())
                .orderByAsc(PayRefund::getId)));
        return detail;
    }

    private PayOrder requireOrder(String orderNo) {
        PayOrder order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(404, "PAY_4004", "订单不存在");
        }
        return order;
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
        vo.setBuyerId(order.getBuyerId());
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
            case "DUPLICATE" -> "重复支付待退款";
            case "REFUNDED" -> "已退款";
            default -> status;
        };
    }
}
