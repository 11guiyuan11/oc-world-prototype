ALTER TABLE oc_relation_layout ADD COLUMN scope VARCHAR(16) NOT NULL DEFAULT 'TEAM' AFTER world_id;
ALTER TABLE oc_relation_layout ADD COLUMN user_id BIGINT NOT NULL DEFAULT 0 AFTER scope;
ALTER TABLE oc_relation_layout ADD COLUMN pinned_json JSON NULL AFTER layout_json;
ALTER TABLE oc_relation_layout DROP INDEX uk_world;
ALTER TABLE oc_relation_layout ADD UNIQUE KEY uk_world_scope_user (world_id, scope, user_id);

CREATE TABLE IF NOT EXISTS oc_relation_layout_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    world_id BIGINT NOT NULL,
    scope VARCHAR(16) NOT NULL,
    user_id BIGINT NOT NULL DEFAULT 0,
    layout_json JSON NOT NULL,
    pinned_json JSON NULL,
    version INT NOT NULL DEFAULT 0,
    created_by BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_world_scope_user (world_id, scope, user_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='3D关系布局历史';
