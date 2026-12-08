CREATE TABLE IF NOT EXISTS oc_entitlement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    plan_code VARCHAR(32) NOT NULL,
    source_type VARCHAR(16) NOT NULL DEFAULT 'ADMIN',
    source_id BIGINT NOT NULL DEFAULT 0,
    start_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_time DATETIME DEFAULT NULL COMMENT 'NULL=永久',
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/REVOKED/EXPIRED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_plan_source (user_id, plan_code, source_id),
    KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户权益';

CREATE TABLE IF NOT EXISTS oc_credit_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    balance INT NOT NULL DEFAULT 0,
    total_purchased INT NOT NULL DEFAULT 0,
    total_consumed INT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点数账户';

CREATE TABLE IF NOT EXISTS oc_credit_ledger (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    change_amount INT NOT NULL COMMENT '正数入账，负数消耗',
    balance_after INT NOT NULL,
    type VARCHAR(20) NOT NULL COMMENT 'PURCHASE/CONSUME/REFUND/GRANT/ADJUST/RELEASE',
    ref_type VARCHAR(20) DEFAULT NULL,
    ref_id BIGINT DEFAULT NULL,
    idempotency_key VARCHAR(96) DEFAULT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_idem (idempotency_key),
    KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点数流水';

CREATE TABLE IF NOT EXISTS oc_credit_hold (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    request_id VARCHAR(64) NOT NULL,
    amount INT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'HELD' COMMENT 'HELD/SETTLED/RELEASED',
    feature VARCHAR(32) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_request (request_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点数预扣';

CREATE TABLE IF NOT EXISTS oc_ai_usage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    feature VARCHAR(32) NOT NULL,
    model VARCHAR(64) NOT NULL,
    prompt_tokens INT DEFAULT 0,
    completion_tokens INT DEFAULT 0,
    cost DECIMAL(10,4) DEFAULT 0.0000,
    credit_cost INT DEFAULT 0,
    latency_ms INT DEFAULT 0,
    status VARCHAR(16) NOT NULL COMMENT 'SUCCESS/FAILED',
    request_id VARCHAR(64) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_request (request_id),
    KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 用量';

INSERT IGNORE INTO oc_credit_account (user_id, balance, total_purchased, total_consumed)
SELECT id, 0, 0, 0 FROM sys_user WHERE deleted = 0;
