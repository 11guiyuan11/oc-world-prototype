-- 支付宝沙箱支付：订单、支付流水、状态日志、退款单
-- 金额统一 DECIMAL(10,2)，状态使用 VARCHAR 便于扩展。

CREATE TABLE IF NOT EXISTS oc_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no VARCHAR(40) NOT NULL COMMENT '业务订单号',
    user_id BIGINT NOT NULL COMMENT '下单用户',
    workspace_id BIGINT DEFAULT NULL COMMENT '关联工作区',
    item_type VARCHAR(20) NOT NULL COMMENT 'PLAN / CREDIT_PACK',
    item_code VARCHAR(40) NOT NULL COMMENT '商品编码',
    item_name VARCHAR(120) NOT NULL COMMENT '商品快照名称',
    amount DECIMAL(10,2) NOT NULL COMMENT '应付金额',
    currency CHAR(3) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/FULFILLED/CLOSED/REFUNDED',
    channel VARCHAR(20) NOT NULL DEFAULT 'ALIPAY' COMMENT '支付渠道',
    channel_txn_id VARCHAR(64) DEFAULT NULL COMMENT '渠道交易号',
    idempotency_key VARCHAR(64) DEFAULT NULL COMMENT '创建订单幂等键',
    buyer_id VARCHAR(64) DEFAULT NULL COMMENT '渠道买家标识',
    expire_time DATETIME NOT NULL COMMENT '支付过期时间',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    fulfill_time DATETIME DEFAULT NULL COMMENT '履约时间',
    version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    UNIQUE KEY uk_idempotency (idempotency_key),
    UNIQUE KEY uk_channel_txn (channel_txn_id),
    KEY idx_user_status (user_id, status),
    KEY idx_status_expire (status, expire_time),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付订单';

CREATE TABLE IF NOT EXISTS oc_order_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    item_type VARCHAR(20) NOT NULL,
    item_code VARCHAR(40) NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    points INT DEFAULT NULL COMMENT '点数包点数',
    entitlements_json TEXT DEFAULT NULL COMMENT '买断权益快照',
    snapshot_json TEXT DEFAULT NULL COMMENT '完整商品快照',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品快照';

CREATE TABLE IF NOT EXISTS oc_order_status_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    from_status VARCHAR(20) DEFAULT NULL,
    to_status VARCHAR(20) NOT NULL,
    operator_type VARCHAR(20) NOT NULL DEFAULT 'SYSTEM',
    operator_id BIGINT DEFAULT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_order_time (order_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单状态流转日志';

CREATE TABLE IF NOT EXISTS oc_payment (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    channel VARCHAR(20) NOT NULL,
    out_trade_no VARCHAR(40) NOT NULL,
    channel_txn_id VARCHAR(64) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    buyer_id VARCHAR(64) DEFAULT NULL,
    raw_notify TEXT DEFAULT NULL COMMENT '渠道回调原始报文',
    notify_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_channel_txn (channel_txn_id),
    KEY idx_order (order_id),
    KEY idx_out_trade_no (out_trade_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水';

CREATE TABLE IF NOT EXISTS oc_refund (
    id BIGINT NOT NULL AUTO_INCREMENT,
    refund_no VARCHAR(40) NOT NULL,
    order_id BIGINT NOT NULL,
    payment_id BIGINT DEFAULT NULL,
    amount DECIMAL(10,2) NOT NULL,
    reason VARCHAR(255) DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAILED',
    channel_refund_id VARCHAR(64) DEFAULT NULL,
    raw_response TEXT DEFAULT NULL,
    operator_id BIGINT DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refund_no (refund_no),
    KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款单（管理端备用）';
