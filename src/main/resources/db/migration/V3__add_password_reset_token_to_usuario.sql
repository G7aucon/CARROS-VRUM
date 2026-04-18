ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS password_reset_token VARCHAR(255);

ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS password_reset_token_expiracao TIMESTAMP;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_indexes
        WHERE schemaname = 'public'
          AND indexname = 'idx_usuario_password_reset_token'
    ) THEN
        CREATE UNIQUE INDEX idx_usuario_password_reset_token
            ON usuario (password_reset_token)
            WHERE password_reset_token IS NOT NULL;
    END IF;
END $$;
