CREATE TABLE refresh_tokens(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUId NOT NULL REFERENCES users(id),
    token_hash varchar(64) NOT NULL,
    expires_at TIMESTAMPTZ not null,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ not null DEFAULT now()
);