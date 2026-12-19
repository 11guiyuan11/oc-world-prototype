package com.ocreate.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminOrderVO {

    private Long id;
    private String orderNo;
    private Long userId;
    private String userEmail;
    private String userNickname;
    private String itemType;
    private String itemCode;
    private String itemName;
    private BigDecimal amount;
    private String status;
    private String statusText;
    private String channel;
    private String channelTxnId;
    private String buyerId;
    private LocalDateTime payTime;
    private LocalDateTime fulfillTime;
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
}
