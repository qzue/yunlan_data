ALTER TABLE sys_user
  ADD COLUMN token_version INT NOT NULL DEFAULT 0 COMMENT '令牌版本，递增后旧JWT失效'
  AFTER password_updated_time;
