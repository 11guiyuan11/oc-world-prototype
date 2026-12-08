package com.ocreate.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocreate.common.exception.BusinessException;
import com.ocreate.common.result.PageResult;
import com.ocreate.config.AlipayProperties;
import com.ocreate.dto.CreateOrderRequest;
import com.ocreate.entity.CreditPack;
import com.ocreate.entity.PayOrder;
import com.ocreate.entity.PayOrderItem;
import com.ocreate.entity.PayOrderStatusLog;
import com.ocreate.entity.Plan;
import com.ocreate.mapper.CreditPackMapper;
import com.ocreate.mapper.PayOrderItemMapper;
import com.ocreate.mapper.PayOrderMapper;
import com.ocreate.mapper.PayOrderStatusLogMapper;
import com.ocreate.mapper.PlanMapper;
import com.ocreate.payment.PaymentChannel;
import com.ocreate.vo.OrderCreateVO;
import com.ocreate.vo.OrderListItemVO;
import com.ocreate.vo.OrderStatusVO;
import com.ocreate.vo.PaymentConfigVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final DateTimeFormatter ORDER_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final int EXPIRE_MINUTES = 30;

    private final PayOrderMapper orderMapper;
    private final PayOrderItemMapper orderItemMapper;
    private final PayOrderStatusLogMapper statusLogMapper;
    private final PlanMapper planMapper;
    private final CreditPackMapper creditPackMapper;
    private final PaymentChannel paymentChannel;
    private final OrderFulfillmentService fulfillmentService;
    private final EntitlementService entitlementService;
    private final AlipayProperties alipayProperties;
    private final ObjectMapper objectMapper;

    public PaymentConfigVO config() {
        PaymentConfigVO vo = new PaymentConfigVO();
        vo.setEnabled(paymentChannel.configured());
        vo.setSandbox(alipayProperties.isSandbox());
        vo.setChannel(paymentChannel.code());
        vo.setReason(paymentChannel.configurationError());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderCreateVO createOrder(Long userId, CreateOrderRequest request, String idempotencyKey) {
        if (!paymentChannel.configured()) {
            throw new BusinessException(503, "PAY_5001",
                    paymentChannel.configurationError() == null ? "支付宝沙箱支付未配置" : paymentChannel.configurationError());
        }
        String key = idempotencyKey == null || idempotencyKey.isBlank()
                ? UUID.randomUUID().toString()
                : idempotencyKey.trim();
        if (key.length() > 64) {
            throw new BusinessException(400, "PAY_4008", "幂等键过长");
        }

        PayOrder existing = orderMapper.selectOne(Wrappers.<PayOrder>lambdaQuery()
                .eq(PayOrder::getIdempotencyKey, key)
                .last("LIMIT 1"));
        if (existing != null) {
            if (!existing.getUserId().equals(userId)) {
                throw new BusinessException(409, "PAY_4009", "幂等键已被其他用户使用");
            }
            OrderCreateVO vo = toCreateVO(existing);
            if ("PENDING".equals(existing.getStatus()) && existing.getExpireTime().isAfter(LocalDateTime.now())) {
                vo.setPayHtml(paymentChannel.createPagePay(existing));
            } else if ("FULFILLED".equals(existing.getStatus())) {
                vo.setAlreadyFulfilled(true);
            } else {
                throw new BusinessException(409, "PAY_4010", "该订单已关闭，请重新下单");
            }
            return vo;
        }

        ItemSnapshot item = resolveItem(userId, request);
        PayOrder order = new PayOrder();
        order.setOrderNo(nextOrderNo());
        order.setUserId(userId);
        order.setItemType(request.getItemType());
        order.setItemCode(request.getItemCode());
        order.setItemName(item.name());
        order.setAmount(item.amount());
        order.setCurrency("CNY");
        order.setStatus("PENDING");
        order.setChannel(paymentChannel.code());
        order.setIdempotencyKey(key);
        order.setExpireTime(LocalDateTime.now().plusMinutes(EXPIRE_MINUTES));
        orderMapper.insert(order);

        PayOrderItem orderItem = new PayOrderItem();
        orderItem.setOrderId(order.getId());
        orderItem.setItemType(request.getItemType());
        orderItem.setItemCode(request.getItemCode());
        orderItem.setItemName(item.name());
        orderItem.setPrice(item.amount());
        orderItem.setQuantity(1);
        orderItem.setPoints(item.points());
        orderItem.setEntitlementsJson(item.entitlementsJson());
        orderItem.setSnapshotJson(item.snapshotJson());
        orderItemMapper.insert(orderItem);

        PayOrderStatusLog statusLog = new PayOrderStatusLog();
        statusLog.setOrderId(order.getId());
        statusLog.setFromStatus(null);
        statusLog.setToStatus("PENDING");
        statusLog.setOperatorType("USER");
        statusLog.setOperatorId(userId);
        statusLog.setRemark("创建支付订单");
        statusLogMapper.insert(statusLog);

        OrderCreateVO vo = toCreateVO(order);
        vo.setPayHtml(paymentChannel.createPagePay(order));
        log.info("创建支付订单 orderNo={}, userId={}, item={}/{}",
                order.getOrderNo(), userId, request.getItemType(), request.getItemCode());
        return vo;
    }

    public OrderStatusVO status(Long userId, String orderNo) {
        PayOrder order = requireUserOrder(userId, orderNo);
        if ("PENDING".equals(order.getStatus()) && paymentChannel.configured()) {
            syncPending(order);
        }
        return OrderStatusVO.from(orderMapper.selectByOrderNo(orderNo));
    }

    public PageResult<OrderListItemVO> list(Long userId, long current, long size) {
        Page<PayOrder> page = new Page<>(Math.max(current, 1), Math.min(Math.max(size, 1), 50));
        Page<PayOrder> result = orderMapper.selectPage(page, Wrappers.<PayOrder>lambdaQuery()
                .eq(PayOrder::getUserId, userId)
                .orderByDesc(PayOrder::getId));
        return PageResult.of(result.convert(OrderListItemVO::from));
    }

    public String handleNotify(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "failure";
        }
        if (!paymentChannel.verifyNotify(params)) {
            log.warn("支付宝回调验签失败 outTradeNo={}", params.get("out_trade_no"));
            return "failure";
        }
        String appId = params.get("app_id");
        if (alipayProperties.getAppId() != null && !alipayProperties.getAppId().equals(appId)) {
            log.warn("支付宝回调 app_id 不匹配: {}", appId);
            return "failure";
        }
        String sellerId = params.get("seller_id");
        if (alipayProperties.getSellerId() != null && !alipayProperties.getSellerId().isBlank()
                && sellerId != null && !alipayProperties.getSellerId().equals(sellerId)) {
            log.warn("支付宝回调 seller_id 不匹配: {}", sellerId);
            return "failure";
        }
        String outTradeNo = params.get("out_trade_no");
        String tradeStatus = params.get("trade_status");
        if (outTradeNo == null || tradeStatus == null) {
            return "failure";
        }
        if ("TRADE_CLOSED".equals(tradeStatus)) {
            closePending(outTradeNo, "支付宝交易关闭");
            return "success";
        }
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus)) {
            return "success";
        }
        try {
            BigDecimal amount = new BigDecimal(params.get("total_amount"));
            fulfillmentService.fulfill(
                    outTradeNo,
                    params.get("trade_no"),
                    amount,
                    params.get("buyer_id"),
                    toJson(params)
            );
            return "success";
        } catch (Exception exception) {
            log.error("支付宝回调履约失败 outTradeNo={}", outTradeNo, exception);
            return "failure";
        }
    }

    @Scheduled(fixedDelay = 60_000)
    public void closeExpiredOrders() {
        var expired = orderMapper.selectList(Wrappers.<PayOrder>lambdaQuery()
                .eq(PayOrder::getStatus, "PENDING")
                .lt(PayOrder::getExpireTime, LocalDateTime.now())
                .last("LIMIT 100"));
        for (PayOrder order : expired) {
            closePending(order.getOrderNo(), "订单超时关闭");
        }
    }

    private void syncPending(PayOrder order) {
        try {
            PaymentChannel.TradeQueryResult result = paymentChannel.query(order.getOrderNo());
            if (result == null || !"TRADE_SUCCESS".equals(result.tradeStatus())
                    && !"TRADE_FINISHED".equals(result.tradeStatus())) {
                return;
            }
            if (result.totalAmount() == null || order.getAmount().compareTo(result.totalAmount()) != 0) {
                log.warn("支付宝主动查询金额不一致 orderNo={}", order.getOrderNo());
                return;
            }
            fulfillmentService.fulfill(
                    order.getOrderNo(),
                    result.tradeNo(),
                    result.totalAmount(),
                    result.buyerId(),
                    "{\"source\":\"query\"}"
            );
        } catch (Exception exception) {
            log.warn("同步支付宝订单失败 orderNo={}", order.getOrderNo(), exception);
        }
    }

    private void closePending(String orderNo, String remark) {
        PayOrder order = orderMapper.selectByOrderNoForUpdate(orderNo);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            return;
        }
        order.setStatus("CLOSED");
        if (orderMapper.updateById(order) == 0) {
            return;
        }
        PayOrderStatusLog statusLog = new PayOrderStatusLog();
        statusLog.setOrderId(order.getId());
        statusLog.setFromStatus("PENDING");
        statusLog.setToStatus("CLOSED");
        statusLog.setOperatorType("SYSTEM");
        statusLog.setRemark(remark);
        statusLogMapper.insert(statusLog);
    }

    private ItemSnapshot resolveItem(Long userId, CreateOrderRequest request) {
        try {
            if ("PLAN".equals(request.getItemType())) {
                Plan plan = planMapper.selectOne(Wrappers.<Plan>lambdaQuery()
                        .eq(Plan::getCode, request.getItemCode())
                        .eq(Plan::getActive, 1)
                        .last("LIMIT 1"));
                if (plan == null) {
                    throw new BusinessException(404, "PAY_4011", "商品不存在或已下架");
                }
                if (!"LIFETIME".equals(plan.getCode())) {
                    throw new BusinessException(400, "PAY_4012", "该计划暂不支持购买");
                }
                if (entitlementService.hasLifetime(userId)) {
                    throw new BusinessException(409, "PAY_4013", "你已拥有买断版，无需重复购买");
                }
                Map<String, Object> snapshot = new LinkedHashMap<>();
                snapshot.put("type", "PLAN");
                snapshot.put("code", plan.getCode());
                snapshot.put("name", plan.getName());
                snapshot.put("price", plan.getPrice());
                snapshot.put("entitlements", plan.getEntitlementsJson());
                return new ItemSnapshot(plan.getName(), plan.getPrice(), null,
                        plan.getEntitlementsJson(), objectMapper.writeValueAsString(snapshot));
            }
            if ("CREDIT_PACK".equals(request.getItemType())) {
                CreditPack pack = creditPackMapper.selectOne(Wrappers.<CreditPack>lambdaQuery()
                        .eq(CreditPack::getCode, request.getItemCode())
                        .eq(CreditPack::getActive, 1)
                        .last("LIMIT 1"));
                if (pack == null) {
                    throw new BusinessException(404, "PAY_4011", "商品不存在或已下架");
                }
                Map<String, Object> snapshot = new LinkedHashMap<>();
                snapshot.put("type", "CREDIT_PACK");
                snapshot.put("code", pack.getCode());
                snapshot.put("name", pack.getName());
                snapshot.put("price", pack.getPrice());
                snapshot.put("points", pack.getPoints());
                return new ItemSnapshot(pack.getName(), pack.getPrice(), pack.getPoints(),
                        null, objectMapper.writeValueAsString(snapshot));
            }
            throw new BusinessException(400, "PAY_4014", "商品类型不合法");
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException(500, "PAY_5005", "商品快照生成失败");
        }
    }

    private PayOrder requireUserOrder(Long userId, String orderNo) {
        PayOrder order = orderMapper.selectByOrderNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "PAY_4004", "订单不存在");
        }
        return order;
    }

    private OrderCreateVO toCreateVO(PayOrder order) {
        OrderCreateVO vo = new OrderCreateVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setItemName(order.getItemName());
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        return vo;
    }

    private String nextOrderNo() {
        return "OC" + LocalDateTime.now().format(ORDER_TIME)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }

    private String toJson(Map<String, String> params) {
        try {
            return objectMapper.writeValueAsString(params);
        } catch (Exception exception) {
            return "{}";
        }
    }

    private record ItemSnapshot(String name, BigDecimal amount, Integer points,
                                String entitlementsJson, String snapshotJson) {
    }
}
