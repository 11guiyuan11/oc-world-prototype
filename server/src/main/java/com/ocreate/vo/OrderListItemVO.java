package com.ocreate.vo;

import com.ocreate.entity.PayOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderListItemVO {

    private String orderNo;
    private String itemType;
    private String itemCode;
    private String itemName;
    private BigDecimal amount;
    private String status;
    private String statusText;
    private LocalDateTime payTime;
    private LocalDateTime createTime;

    public static OrderListItemVO from(PayOrder order) {
        OrderListItemVO vo = new OrderListItemVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setItemType(order.getItemType());
        vo.setItemCode(order.getItemCode());
        vo.setItemName(order.getItemName());
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusText(OrderStatusVO.from(order).getStatusText());
        vo.setPayTime(order.getPayTime());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }
}
