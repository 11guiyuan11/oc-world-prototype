package com.ocreate.vo;

import lombok.Data;

@Data
public class PaymentConfigVO {

    private boolean enabled;
    private boolean sandbox;
    private String channel;
    private String reason;
}
