ALTER TABLE users RENAME COLUMN language TO native_language;
ALTER TABLE users ADD COLUMN study_language VARCHAR(5) NOT NULL DEFAULT 'en';
