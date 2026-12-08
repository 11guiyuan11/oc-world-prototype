ALTER TABLE oc_map_node
    ADD COLUMN description VARCHAR(500) NULL AFTER name,
    ADD COLUMN image_width INT NULL AFTER image_url,
    ADD COLUMN image_height INT NULL AFTER image_width,
    ADD COLUMN min_zoom DECIMAL(4,2) NOT NULL DEFAULT 0.50 AFTER image_height,
    ADD COLUMN max_zoom DECIMAL(4,2) NOT NULL DEFAULT 4.00 AFTER min_zoom,
    ADD COLUMN settings_json JSON NULL AFTER max_zoom,
    ADD COLUMN updated_by BIGINT NULL AFTER user_id;

ALTER TABLE oc_map_marker
    ADD COLUMN version INT NOT NULL DEFAULT 0 AFTER map_node_id,
    ADD COLUMN icon VARCHAR(32) NULL AFTER color,
    ADD COLUMN marker_type VARCHAR(32) NOT NULL DEFAULT 'CITY' AFTER icon,
    ADD COLUMN importance INT NOT NULL DEFAULT 0 AFTER marker_type,
    ADD COLUMN label_visible TINYINT NOT NULL DEFAULT 1 AFTER importance,
    ADD COLUMN character_id BIGINT NULL AFTER codex_id,
    ADD COLUMN event_id BIGINT NULL AFTER character_id,
    ADD COLUMN target_map_node_id BIGINT NULL AFTER event_id;

CREATE TABLE IF NOT EXISTS oc_map_shape (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    map_node_id BIGINT NOT NULL,
    world_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    shape_type VARCHAR(16) NOT NULL DEFAULT 'POLYGON',
    points_json JSON NOT NULL,
    label VARCHAR(80) DEFAULT NULL,
    style_json JSON DEFAULT NULL,
    version INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_map_shape_node (map_node_id),
    KEY idx_map_shape_world (world_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图区域/图形';

CREATE TABLE IF NOT EXISTS oc_map_route (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    map_node_id BIGINT NOT NULL,
    world_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    source_marker_id BIGINT DEFAULT NULL,
    target_marker_id BIGINT DEFAULT NULL,
    points_json JSON NOT NULL,
    label VARCHAR(80) DEFAULT NULL,
    style_json JSON DEFAULT NULL,
    version INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_map_route_node (map_node_id),
    KEY idx_map_route_world (world_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图路线';

CREATE TABLE IF NOT EXISTS oc_map_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    map_node_id BIGINT NOT NULL,
    world_id BIGINT NOT NULL,
    snapshot_json JSON NOT NULL,
    version INT NOT NULL DEFAULT 0,
    created_by BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_map_history_node (map_node_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地图快照历史';
