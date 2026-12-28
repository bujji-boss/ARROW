CREATE TABLE IF NOT EXISTS arrow_quota (id TEXT PRIMARY KEY, account TEXT NOT NULL, bucket TEXT NOT NULL, category TEXT NOT NULL, created INTEGER NOT NULL);
CREATE INDEX IF NOT EXISTS quota_scope ON arrow_quota(category,bucket,account);
CREATE TABLE IF NOT EXISTS arrow_consent (account TEXT PRIMARY KEY, version INTEGER NOT NULL, accepted INTEGER NOT NULL);
