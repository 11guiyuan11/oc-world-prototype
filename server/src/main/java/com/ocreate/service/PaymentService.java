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
import com.ocreate.mapper.SysUserMapper;
import com.ocreate.payment.PaymentChannel;
import com.ocreate.vo.OrderCreateVO;
import com.ocreate.vo.OrderListItemVO;
import com.ocreate.vo.OrderStatusVO;
import com.ocreate.vo.PaymentConfigVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final DateTimeFormatter ORDER_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 64;

    private final PayOrderMapper orderMapper;
    private final PayOrderItemMapper orderItemMapper;
    private final PayOrderStatusLogMapper statusLogMapper;
    private final PlanMapper planMapper;
    private final CreditPackMapper creditPackMapper;
    private final SysUserMapper sysUserMapper;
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
        ensureConfigured();
        String key = normalizeIdempotencyKey(idempotencyKey);

        // 以用户行锁串行化同一用户的创建与买断挂起单判断，避免并发创建两笔买断订单。
        sysUserMapper.lockById(userId);

        PayOrder existing = findByIdempotencyKey(key);
        if (existing != null) {
            return existingOrderResult(existing, userId);
        }

        if ("PLAN".equals(request.getItemType())) {
            if (entitlementService.hasLifetime(userId)) {
                throw new BusinessException(409, "PAY_4013", "你已拥有买断版，无需重复购买");
            }
            PayOrder pendingPlan = orderMapper.selectOne(Wrappers.<PayOrder>lambdaQuery()
                    .eq(PayOrder::getUserId, userId)
                    .eq(PayOrder::getItemType, "PLAN")
                    .eq(PayOrder::getItemCode, request.getItemCode())
                    .eq(PayOrder::getStatus, "PENDING")
                    .orderByAsc(PayOrder::getId)
                    .last("LIMIT 1"));
            if (pendingPlan != null) {
                if (pendingPlan.getExpireTime() != null && pendingPlan.getExpireTime().isAfter(LocalDateTime.now())) {
                    return payResult(pendingPlan);
                }
                throw new BusinessException(409, "PAY_4015", "有一笔已超时的待支付买断订单正在对账，请稍后重试");
            }
        }

        ItemSnapshot item = resolveItem(userId, request);
        PayOrder order = new PayOrder();
        order.setUserId(userId);
        order.setItemType(request.getItemType());
        order.setItemCode(request.getItemCode());
        order.setItemName(item.name());
        order.setAmount(item.amount());
        order.setCurrency("CNY");
        order.setStatus("PENDING");
        order.setChannel(paymentChannel.code());
        order.setIdempotencyKey(key);
        order.setExpireTime(LocalDateTime.now().plusMinutes(alipayProperties.localExpireMinutes()));

        boolean inserted = false;
        for (int attempt = 0; attempt < 3 && !inserted; attempt++) {
            order.setId(null);
            order.setOrderNo(nextOrderNo());
            try {
                orderMapper.insert(order);
                inserted = true;
            } catch (DuplicateKeyException exception) {
                PayOrder concurrent = findByIdempotencyKey(key);
                if (concurrent != null) {
                    return existingOrderResult(concurrent, userId);
                }
                log.warn("订单号冲突，重试生成 orderNo={}, attempt={}", order.getOrderNo(), attempt + 1);
            }
        }
        if (!inserted) {
            throw new BusinessException(409, "PAY_4016", "订单号生成冲突，请重试");
        }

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

        OrderCreateVO vo = payResult(order);
        log.info("创建支付订单 orderNo={}, userId={}, item={}/{}",
                order.getOrderNo(), userId, request.getItemType(), request.getItemCode());
        return vo;
    }

    /**
     * 已有待支付订单恢复支付，供订单列表/结果页“继续支付”使用。
     */
    public OrderCreateVO resumePay(Long userId, String orderNo) {
        ensureConfigured();
        PayOrder order = requireUserOrder(userId, orderNo);
        if ("FULFILLED".equals(order.getStatus())) {
            OrderCreateVO vo = toCreateVO(order);
            vo.setAlreadyFulfilled(true);
            return vo;
        }
        if ("DUPLICATE".equals(order.getStatus()) || "REFUNDED".equals(order.getStatus())) {
            throw new BusinessException(409, "PAY_4017", "该订单为重复支付或已退款，不能继续支付");
        }
        if ("CLOSED".equals(order.getStatus())) {
            throw new BusinessException(409, "PAY_4010", "该订单已关闭，请重新下单");
        }
        if (order.getExpireTime() == null || !order.getExpireTime().isAfter(LocalDateTime.now())) {
            syncPending(order);
            order = orderMapper.selectByOrderNo(orderNo);
            if ("FULFILLED".equals(order.getStatus())) {
                OrderCreateVO vo = toCreateVO(order);
                vo.setAlreadyFulfilled(true);
                return vo;
            }
            if ("DUPLICATE".equals(order.getStatus())) {
                throw new BusinessException(409, "PAY_4017", "该订单为重复支付，已登记退款，请联系管理员");
            }
            throw new BusinessException(409, "PAY_4010", "该订单已超时，请重新下单");
        }
        return payResult(order);
    }

    public OrderStatusVO status(Long userId, String orderNo) {
        PayOrder order = requireUserOrder(userId, orderNo);
        if ("PENDING".equals(order.getStatus()) && paymentChannel.configured()) {
            syncPending(order);
            order = orderMapper.selectByOrderNo(orderNo);
        }
        return OrderStatusVO.from(order);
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
        if (!StringUtils.hasText(appId) || !appId.equals(alipayProperties.getAppId())) {
            log.warn("支付宝回调 app_id 不匹配: {}", appId);
            return "failure";
        }
        String sellerId = params.get("seller_id");
        if (!StringUtils.hasText(sellerId) || !sellerId.equals(alipayProperties.getSellerId())) {
            log.warn("支付宝回调 seller_id 不匹配: {}", sellerId);
            return "failure";
        }
        String outTradeNo = params.get("out_trade_no");
        String tradeStatus = params.get("trade_status");
        if (outTradeNo == null || tradeStatus == null) {
            return "failure";
        }
        if ("TRADE_CLOSED".equals(tradeStatus)) {
            fulfillmentService.close(outTradeNo, "支付宝交易关闭");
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

    /**
     * 对超时待支付订单做处理：先查询支付宝，已支付则补履约；确认未支付则关闭支付宝交易后再关本地单。
     * 查询失败或关闭失败时保留 PENDING，下一轮重试，避免误关已支付订单。
     */
    @Scheduled(fixedDelay = 60_000)
    public void closeExpiredOrders() {
        if (!paymentChannel.configured()) {
            return;
        }
        List<PayOrder> expired = orderMapper.selectList(Wrappers.<PayOrder>lambdaQuery()
                .eq(PayOrder::getStatus, "PENDING")
                .lt(PayOrder::getExpireTime, LocalDateTime.now())
                .orderByAsc(PayOrder::getId)
                .last("LIMIT 100"));
        for (PayOrder order : expired) {
            try {
                reconcileExpired(order);
            } catch (Exception exception) {
                log.warn("超时关单对账异常 orderNo={}", order.getOrderNo(), exception);
            }
        }
    }

    /**
     * 补偿回调丢失：定期查询创建超过 2 分钟仍在待支付的订单。
     */
    @Scheduled(fixedDelay = 120_000)
    public void syncPendingOrders() {
        if (!paymentChannel.configured()) {
            return;
        }
        List<PayOrder> pending = orderMapper.selectList(Wrappers.<PayOrder>lambdaQuery()
                .eq(PayOrder::getStatus, "PENDING")
                .lt(PayOrder::getCreateTime, LocalDateTime.now().minusMinutes(2))
                .orderByAsc(PayOrder::getId)
                .last("LIMIT 50"));
        for (PayOrder order : pending) {
            try {
                syncPending(order);
            } catch (Exception exception) {
                log.warn("主动同步待支付订单异常 orderNo={}", order.getOrderNo(), exception);
            }
        }
    }

    /**
     * 管理端手动对账：查询支付宝并推进履约/关单。已支付但本地 CLOSED 的订单也会补履约。
     */
    public PayOrder reconcileOrderForAdmin(String orderNo) {
        ensureConfigured();
        PayOrder order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(404, "PAY_4004", "订单不存在");
        }
        if ("FULFILLED".equals(order.getStatus())
                || "DUPLICATE".equals(order.getStatus())
                || "REFUNDED".equals(order.getStatus())) {
            return order;
        }
        PaymentChannel.TradeQueryResult result = paymentChannel.query(orderNo);
        if (result == null || result.state() == PaymentChannel.TradeQueryState.ERROR) {
            throw new BusinessException(502, "PAY_5021", "支付宝查询失败，请稍后重试");
        }
        switch (result.state()) {
            case PAID -> {
                fulfillFromQuery(order, result, "admin-sync");
                return orderMapper.selectByOrderNo(orderNo);
            }
            case CLOSED -> {
                fulfillmentService.close(orderNo, "管理端对账：支付宝交易已关闭");
                return orderMapper.selectByOrderNo(orderNo);
            }
            case WAIT_PAY -> {
                if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
                    closeOnProvider(orderNo, "管理端对账：超时关单");
                    return orderMapper.selectByOrderNo(orderNo);
                }
                return order;
            }
            case NOT_EXIST -> {
                if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
                    closeOnProvider(orderNo, "管理端对账：支付宝交易不存在，超时关单");
                    return orderMapper.selectByOrderNo(orderNo);
                }
                return order;
            }
            default -> throw new BusinessException(502, "PAY_5021", "支付宝查询结果异常");
        }
    }

    private void reconcileExpired(PayOrder order) {
        PaymentChannel.TradeQueryResult result = paymentChannel.query(order.getOrderNo());
        if (result == null || result.state() == PaymentChannel.TradeQueryState.ERROR) {
            log.warn("超时订单查询支付宝失败，保留待支付稍后重试 orderNo={}", order.getOrderNo());
            return;
        }
        switch (result.state()) {
            case PAID -> fulfillFromQuery(order, result, "close-expired");
            case CLOSED, NOT_EXIST -> fulfillmentService.close(order.getOrderNo(),
                    result.state() == PaymentChannel.TradeQueryState.CLOSED
                            ? "支付宝交易已关闭，超时关单" : "支付宝交易不存在，超时关单");
            case WAIT_PAY -> closeOnProvider(order.getOrderNo(), "支付宝交易已关闭，超时关单");
            default -> log.warn("超时订单查询到未知状态 orderNo={}, state={}", order.getOrderNo(), result.state());
        }
    }

    private void closeOnProvider(String orderNo, String remark) {
        PaymentChannel.CloseResult closeResult = paymentChannel.close(orderNo);
        if (closeResult == null || !closeResult.safeToClose()) {
            log.warn("支付宝关单失败，保留待支付稍后重试 orderNo={}, state={}, msg={}",
                    orderNo, closeResult == null ? null : closeResult.state(),
                    closeResult == null ? null : closeResult.message());
            return;
        }
        fulfillmentService.close(orderNo, remark);
    }

    private void fulfillFromQuery(PayOrder order, PaymentChannel.TradeQueryResult result, String source) {
        if (result.totalAmount() == null || order.getAmount().compareTo(result.totalAmount()) != 0) {
            log.error("支付宝主动查询金额不一致，转人工核查 orderNo={}, amount={}, paid={}",
                    order.getOrderNo(), order.getAmount(), result.totalAmount());
            return;
        }
        fulfillmentService.fulfill(
                order.getOrderNo(),
                result.tradeNo(),
                result.totalAmount(),
                result.buyerId(),
                "{\"source\":\"" + source + "\"}"
        );
    }

    private void syncPending(PayOrder order) {
        try {
            PaymentChannel.TradeQueryResult result = paymentChannel.query(order.getOrderNo());
            if (result == null || result.state() == PaymentChannel.TradeQueryState.ERROR) {
                return;
            }
            if (result.state() == PaymentChannel.TradeQueryState.PAID) {
                fulfillFromQuery(order, result, "query");
            } else if (result.state() == PaymentChannel.TradeQueryState.CLOSED) {
                fulfillmentService.close(order.getOrderNo(), "支付宝交易已关闭");
            }
        } catch (Exception exception) {
            log.warn("同步支付宝订单失败 orderNo={}", order.getOrderNo(), exception);
        }
    }

    private void ensureConfigured() {
        if (!paymentChannel.configured()) {
            throw new BusinessException(503, "PAY_5001",
                    paymentChannel.configurationError() == null ? "支付宝沙箱支付未配置" : paymentChannel.configurationError());
        }
    }

    private String normalizeIdempotencyKey(String idempotencyKey) {
        String key = idempotencyKey == null || idempotencyKey.isBlank()
                ? UUID.randomUUID().toString()
                : idempotencyKey.trim();
        if (key.length() > MAX_IDEMPOTENCY_KEY_LENGTH) {
            throw new BusinessException(400, "PAY_4008", "幂等键过长");
        }
        return key;
    }

    private PayOrder findByIdempotencyKey(String key) {
        return orderMapper.selectOne(Wrappers.<PayOrder>lambdaQuery()
                .eq(PayOrder::getIdempotencyKey, key)
                .last("LIMIT 1"));
    }

    private OrderCreateVO existingOrderResult(PayOrder existing, Long userId) {
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(409, "PAY_4009", "幂等键已被其他用户使用");
        }
        OrderCreateVO vo = toCreateVO(existing);
        if ("PENDING".equals(existing.getStatus())) {
            if (existing.getExpireTime() != null && existing.getExpireTime().isAfter(LocalDateTime.now())) {
                vo.setPayHtml(paymentChannel.createPagePay(existing));
                return vo;
            }
            throw new BusinessException(409, "PAY_4010", "该订单已超时，请重新下单");
        }
        if ("FULFILLED".equals(existing.getStatus())) {
            vo.setAlreadyFulfilled(true);
            return vo;
        }
        if ("DUPLICATE".equals(existing.getStatus())) {
            throw new BusinessException(409, "PAY_4017", "该订单为重复支付，已登记退款，请联系管理员");
        }
        throw new BusinessException(409, "PAY_4010", "该订单已关闭，请重新下单");
    }

    private OrderCreateVO payResult(PayOrder order) {
        OrderCreateVO vo = toCreateVO(order);
        vo.setPayHtml(paymentChannel.createPagePay(order));
        return vo;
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

    private record ItemSnapshot(String name, BigDecimal amount, Integer points,
                                String entitlementsJson, String snapshotJson) {
    }
}
