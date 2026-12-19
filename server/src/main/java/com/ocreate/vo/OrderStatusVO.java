package com.ocreate.vo;

import com.ocreate.entity.PayOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderStatusVO {

    private String orderNo;
    private String itemType;
    private String itemCode;
    private String itemName;
    private BigDecimal amount;
    private String status;
    private String statusText;
    private String channel;
    private LocalDateTime payTime;
    private LocalDateTime fulfillTime;
    private LocalDateTime createTime;

    public static OrderStatusVO from(PayOrder order) {
        OrderStatusVO vo = new OrderStatusVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setItemType(order.getItemType());
        vo.setItemCode(order.getItemCode());
        vo.setItemName(order.getItemName());
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusText(statusText(order.getStatus()));
        vo.setChannel(order.getChannel());
        vo.setPayTime(order.getPayTime());
        vo.setFulfillTime(order.getFulfillTime());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }

    private static String statusText(String status) {
        return switch (status == null ? "" : status) {
            case "PENDING" -> "待支付";
            case "FULFILLED" -> "支付成功";
            case "CLOSED" -> "已关闭";
            case "DUPLICATE" -> "重复支付待退款";
            case "REFUNDED" -> "已退款";
            default -> status;
        };
    }
}
