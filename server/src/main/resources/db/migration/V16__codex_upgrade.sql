-- 图鉴条目增强：摘要、封面与置顶
ALTER TABLE oc_codex_entry
    ADD COLUMN summary VARCHAR(255) DEFAULT NULL AFTER title,
    ADD COLUMN cover_url VARCHAR(255) DEFAULT NULL AFTER summary,
    ADD COLUMN pinned TINYINT NOT NULL DEFAULT 0 AFTER tags;

ALTER TABLE oc_codex_entry
    ADD KEY idx_world_pinned (world_id, pinned, update_time);
