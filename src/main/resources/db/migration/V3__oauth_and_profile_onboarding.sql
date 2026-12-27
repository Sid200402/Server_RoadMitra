-- Support OAuth2 login and post-login registration form completion
ALTER TABLE users
    ALTER COLUMN mobile_number DROP NOT NULL;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS oauth_provider VARCHAR(30),
    ADD COLUMN IF NOT EXISTS oauth_subject VARCHAR(255),
    ADD COLUMN IF NOT EXISTS profile_completed BOOLEAN NOT NULL DEFAULT FALSE;

CREATE UNIQUE INDEX IF NOT EXISTS idx_users_oauth_provider_subject
    ON users (oauth_provider, oauth_subject)
    WHERE oauth_provider IS NOT NULL AND oauth_subject IS NOT NULL;
