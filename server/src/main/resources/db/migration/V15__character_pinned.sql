-- 角色置顶，用于概览与角色档案的优先展示
ALTER TABLE oc_character
    ADD COLUMN pinned TINYINT NOT NULL DEFAULT 0 AFTER taboos_json;

ALTER TABLE oc_character
    ADD KEY idx_world_pinned (world_id, pinned, update_time);
