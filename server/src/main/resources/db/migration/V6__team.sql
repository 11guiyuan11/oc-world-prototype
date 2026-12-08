CREATE TABLE IF NOT EXISTS oc_workspace_invitation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    workspace_id BIGINT NOT NULL,
    email VARCHAR(128) NOT NULL,
    role VARCHAR(16) NOT NULL DEFAULT 'EDITOR',
    token_hash CHAR(64) NOT NULL,
    invited_by BIGINT NOT NULL,
    expires_at DATETIME NOT NULL,
    accepted_at DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_token (token_hash),
    KEY idx_workspace (workspace_id),
    KEY idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团队邀请';
