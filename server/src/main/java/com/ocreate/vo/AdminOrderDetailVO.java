package com.ocreate.vo;

import com.ocreate.entity.PayOrderItem;
import com.ocreate.entity.PayOrderStatusLog;
import com.ocreate.entity.PayPayment;
import com.ocreate.entity.PayRefund;
import lombok.Data;

import java.util.List;

@Data
public class AdminOrderDetailVO {

    private AdminOrderVO order;
    private PayOrderItem item;
    private List<PayPayment> payments;
    private List<PayOrderStatusLog> statusLogs;
    private List<PayRefund> refunds;
}
