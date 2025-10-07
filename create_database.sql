-- Script para criar o banco no PostgreSQL
-- Execute este script no PgAdmin 4

-- Criar o banco de dados
CREATE DATABASE java_crud_portfolio
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Portuguese_Brazil.1252'
    LC_CTYPE = 'Portuguese_Brazil.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Comentário
COMMENT ON DATABASE java_crud_portfolio
    IS 'Banco de dados para o projeto Java CRUD Portfolio com Spring Boot';

-- Para verificar se foi criado:
SELECT datname FROM pg_database WHERE datname = 'java_crud_portfolio';