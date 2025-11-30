-- V1__create_tables_marca_carro.sql

-- Cria a tabela de Marca
CREATE TABLE marca (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

-- Cria a tabela de Carro
CREATE TABLE carro (
    id BIGSERIAL PRIMARY KEY,
    modelo VARCHAR(150) NOT NULL,
    descricao TEXT,
    preco NUMERIC(10, 2) NOT NULL,
    marca_id BIGINT,
    CONSTRAINT fk_marca FOREIGN KEY(marca_id) REFERENCES marca(id)
);

-- (Opcional) Inserir algumas marcas e carros iniciais para teste
INSERT INTO marca (nome) VALUES ('Toyota'), ('Honda'), ('Ford');

INSERT INTO carro (modelo, descricao, preco, marca_id) VALUES
('Corolla', 'Sedã compacto confiável e econômico', 90000.00, (SELECT id FROM marca WHERE nome = 'Toyota')),
('Civic', 'Sedã esportivo com excelente performance', 110000.00, (SELECT id FROM marca WHERE nome = 'Honda'));

