ALTER TABLE users ADD COLUMN reset_code VARCHAR(255);
ALTER TABLE users ADD COLUMN reset_code_expires_at TIMESTAMP;