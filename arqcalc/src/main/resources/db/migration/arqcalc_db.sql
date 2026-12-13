CREATE DATABASE IF NOT EXISTS arqcalc_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE arqcalc_db;

CREATE TABLE projetos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cliente VARCHAR(120),
    tipo VARCHAR(50),
    endereco VARCHAR(255),
    descricao TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'EM_ANDAMENTO',
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE terrenos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    projeto_id BIGINT NOT NULL UNIQUE,
    largura DECIMAL(10,2) NOT NULL,
    comprimento DECIMAL(10,2) NOT NULL,
    area_total DECIMAL(12,2) NOT NULL,
    area_permeavel DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_terrenos_projeto
        FOREIGN KEY (projeto_id) REFERENCES projetos(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_terrenos_dimensoes
        CHECK (largura > 0 AND comprimento > 0),
    CONSTRAINT chk_terrenos_areas
        CHECK (area_total >= 0 AND area_permeavel >= 0 AND area_permeavel <= area_total)
);

CREATE TABLE edificacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    projeto_id BIGINT NOT NULL,
    nome VARCHAR(120) NOT NULL,
    area_projecao DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    quantidade_pavimentos INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_edificacoes_projeto
        FOREIGN KEY (projeto_id) REFERENCES projetos(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_edificacoes_valores
        CHECK (area_projecao >= 0 AND quantidade_pavimentos >= 0)
);

CREATE TABLE pavimentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    edificacao_id BIGINT NOT NULL,
    nome VARCHAR(80) NOT NULL,
    area_construida DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_pavimentos_edificacao
        FOREIGN KEY (edificacao_id) REFERENCES edificacoes(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_pavimentos_area
        CHECK (area_construida >= 0)
);