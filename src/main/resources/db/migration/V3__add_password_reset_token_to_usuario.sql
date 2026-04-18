ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS reset_token VARCHAR(36);

ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS reset_token_expiracao TIMESTAMP;

CREATE UNIQUE INDEX IF NOT EXISTS uk_usuario_reset_token
    ON usuario (reset_token)
    WHERE reset_token IS NOT NULL;
