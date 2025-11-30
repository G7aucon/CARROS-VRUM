-- V2__create_users_and_roles.sql

CREATE TABLE usuario (
  id BIGSERIAL PRIMARY KEY,
  nome VARCHAR(100),
  sobrenome VARCHAR(100),
  username VARCHAR(100) NOT NULL UNIQUE,
  email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE usuario_role (
  usuario_id BIGINT NOT NULL,
  role VARCHAR(50) NOT NULL,
  CONSTRAINT fk_usuario FOREIGN KEY(usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

-- Senha para 'admin' é 'admin'
INSERT INTO usuario (username, email, password, enabled) VALUES
('admin', 'admin@teste.com', '$2a$10$3g.PAc181wXDBu9/QZqL9u39v5FPjBXT/j5f3X.a52s5dY2Vcrf3S', true);

-- Senha para 'debs' é 'debs'
INSERT INTO usuario (username, email, password, enabled) VALUES
('debs', 'debs@teste.com', '$2a$10$vY.j2m.9V5i.JyOTf22mU.p2dSPFRb9jCqHn2k5.j2jZ.2U.2U.2U', true);


INSERT INTO usuario_role (usuario_id, role)
SELECT id, 'ROLE_ADMIN' FROM usuario WHERE username = 'admin';

INSERT INTO usuario_role (usuario_id, role)
SELECT id, 'ROLE_USER' FROM usuario WHERE username = 'debs';
