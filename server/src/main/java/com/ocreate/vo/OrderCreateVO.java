package com.ocreate.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderCreateVO {

    private String orderNo;
    private String itemName;
    private BigDecimal amount;
    private String status;
    private String payHtml;
    private boolean alreadyFulfilled;
}
