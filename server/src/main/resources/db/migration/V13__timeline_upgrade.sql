-- 时间轴升级：事件表达力、纪元分组与历史快照
ALTER TABLE oc_timeline_event
    ADD COLUMN event_type VARCHAR(24) NOT NULL DEFAULT 'OTHER' AFTER display_date,
    ADD COLUMN importance TINYINT NOT NULL DEFAULT 0 AFTER event_type,
    ADD COLUMN era_id BIGINT DEFAULT NULL AFTER importance,
    ADD COLUMN sort_order INT NOT NULL DEFAULT 0 AFTER era_id,
    ADD COLUMN tags JSON DEFAULT NULL AFTER character_ids,
    ADD COLUMN location_marker_id BIGINT DEFAULT NULL AFTER image_url,
    ADD COLUMN codex_id BIGINT DEFAULT NULL AFTER location_marker_id,
    ADD COLUMN related_event_ids JSON DEFAULT NULL AFTER codex_id;

ALTER TABLE oc_timeline_event
    ADD KEY idx_world_era_year (world_id, era_id, calendar_year, sort_order);

CREATE TABLE IF NOT EXISTS oc_timeline_era (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    world_id BIGINT NOT NULL,
    workspace_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    start_year INT NOT NULL,
    end_year INT NOT NULL,
    color VARCHAR(16) DEFAULT '#7c3aed',
    description VARCHAR(500) DEFAULT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    deleted TINYINT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_world_years (world_id, start_year, end_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时间轴纪元';

CREATE TABLE IF NOT EXISTS oc_timeline_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    world_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    snapshot_json JSON NOT NULL,
    version INT NOT NULL DEFAULT 0,
    created_by BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_event (event_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时间轴事件历史';
