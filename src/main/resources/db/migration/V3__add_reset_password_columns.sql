ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS reset_token VARCHAR(255),
    ADD COLUMN IF NOT EXISTS reset_token_expiry TIMESTAMP;

CREATE UNIQUE INDEX IF NOT EXISTS ux_usuario_reset_token ON usuario (reset_token);
