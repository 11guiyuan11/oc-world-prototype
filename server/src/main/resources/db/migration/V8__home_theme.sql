ALTER TABLE sys_user ADD COLUMN theme_color VARCHAR(16) NOT NULL DEFAULT '#7c3aed' AFTER avatar_url;
ALTER TABLE sys_user ADD COLUMN home_background VARCHAR(255) NULL AFTER theme_color;
