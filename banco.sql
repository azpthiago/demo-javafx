-- =============================================================
-- Sistema de RH - Script de criação do banco de dados (SQLite)
-- =============================================================

PRAGMA foreign_keys = ON;

-- -------------------------------------------------------------
-- Tabela: departamento
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS departamento (
    id_depto  INTEGER PRIMARY KEY AUTOINCREMENT,
    nome      TEXT    NOT NULL UNIQUE,
    descricao TEXT
);

-- -------------------------------------------------------------
-- Tabela: funcionario
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS funcionario (
    id_funcionario INTEGER PRIMARY KEY AUTOINCREMENT,
    nome           TEXT    NOT NULL,
    cpf            TEXT    NOT NULL UNIQUE,
    cargo          TEXT    NOT NULL,
    salario        REAL    DEFAULT 0,
    data_admissao  TEXT    NOT NULL,
    status         TEXT    NOT NULL DEFAULT 'ATIVO'
                           CHECK(status IN ('ATIVO', 'INATIVO')),
    id_depto       INTEGER REFERENCES departamento(id_depto)
);

-- -------------------------------------------------------------
-- Tabela: ferias
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ferias (
    id_ferias      INTEGER PRIMARY KEY AUTOINCREMENT,
    id_funcionario INTEGER NOT NULL REFERENCES funcionario(id_funcionario),
    data_inicio    TEXT    NOT NULL,
    data_fim       TEXT    NOT NULL,
    dias_totais    INTEGER NOT NULL,
    status         TEXT    NOT NULL DEFAULT 'AGENDADO'
                           CHECK(status IN ('AGENDADO', 'APROVADO', 'CONCLUIDO', 'CANCELADO'))
);

-- -------------------------------------------------------------
-- Tabela: avaliacao
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS avaliacao (
    id_avaliacao   INTEGER PRIMARY KEY AUTOINCREMENT,
    id_funcionario INTEGER NOT NULL REFERENCES funcionario(id_funcionario),
    data_avaliacao TEXT    NOT NULL,
    nota           INTEGER NOT NULL CHECK(nota BETWEEN 1 AND 5),
    observacoes    TEXT
);

-- -------------------------------------------------------------
-- Tabela: usuario
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
    nome       TEXT    NOT NULL,
    login      TEXT    NOT NULL UNIQUE,
    senha      TEXT    NOT NULL,
    perfil     TEXT    NOT NULL DEFAULT 'OPERADOR'
                       CHECK(perfil IN ('ADMIN', 'OPERADOR'))
);

-- =============================================================
-- Dados iniciais
-- =============================================================

-- Usuário administrador padrão
INSERT OR IGNORE INTO usuario (nome, login, senha, perfil)
VALUES ('Administrador', 'admin', '1234', 'ADMIN');

-- Departamentos
INSERT OR IGNORE INTO departamento (nome, descricao)
VALUES ('Tecnologia da Informação', 'Desenvolvimento e infraestrutura');

INSERT OR IGNORE INTO departamento (nome, descricao)
VALUES ('Recursos Humanos', 'Gestão de pessoas');

INSERT OR IGNORE INTO departamento (nome, descricao)
VALUES ('Financeiro', 'Controladoria e finanças');

INSERT OR IGNORE INTO departamento (nome, descricao)
VALUES ('Operações', 'Processos operacionais');

-- Funcionários de exemplo
INSERT INTO funcionario (nome, cpf, cargo, salario, data_admissao, status, id_depto)
SELECT 'Ana Souza', '11111111111', 'Analista de Sistemas', 5800.00, '2023-03-01', 'ATIVO', 1
WHERE NOT EXISTS (SELECT 1 FROM funcionario);

INSERT INTO funcionario (nome, cpf, cargo, salario, data_admissao, status, id_depto)
SELECT 'Carlos Lima', '22222222222', 'Desenvolvedor Java', 6500.00, '2022-07-15', 'ATIVO', 1
WHERE NOT EXISTS (SELECT 1 FROM funcionario WHERE cpf = '22222222222');

INSERT INTO funcionario (nome, cpf, cargo, salario, data_admissao, status, id_depto)
SELECT 'Maria Costa', '33333333333', 'Analista de RH', 4200.00, '2021-11-01', 'ATIVO', 2
WHERE NOT EXISTS (SELECT 1 FROM funcionario WHERE cpf = '33333333333');

INSERT INTO funcionario (nome, cpf, cargo, salario, data_admissao, status, id_depto)
SELECT 'João Pereira', '44444444444', 'Contador', 5100.00, '2020-05-20', 'ATIVO', 3
WHERE NOT EXISTS (SELECT 1 FROM funcionario WHERE cpf = '44444444444');
