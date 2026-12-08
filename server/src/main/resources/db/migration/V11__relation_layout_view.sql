ALTER TABLE oc_relation_layout ADD COLUMN view_type VARCHAR(8) NOT NULL DEFAULT '3D' AFTER world_id;
ALTER TABLE oc_relation_layout DROP INDEX uk_world_scope_user;
ALTER TABLE oc_relation_layout ADD UNIQUE KEY uk_world_view_scope_user (world_id, view_type, scope, user_id);

ALTER TABLE oc_relation_layout_history ADD COLUMN view_type VARCHAR(8) NOT NULL DEFAULT '3D' AFTER world_id;
