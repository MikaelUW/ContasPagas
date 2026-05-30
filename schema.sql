-- Script de Criação do Banco de Dados para a Folha de Pagamento
-- Banco de dados: MySQL

CREATE DATABASE IF NOT EXISTS payroll_db;
USE payroll_db;

CREATE TABLE IF NOT EXISTS funcionarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf_cnpj VARCHAR(18) UNIQUE NOT NULL,
    tipo VARCHAR(5) NOT NULL, -- 'CLT' ou 'PJ'
    salario_base DOUBLE NOT NULL,
    
    -- Dados Bancários (Composição)
    banco VARCHAR(50) NOT NULL,
    agencia VARCHAR(10) NOT NULL,
    conta VARCHAR(20) NOT NULL,
    tipo_conta VARCHAR(20) NOT NULL,
    
    -- Atributos Específicos CLT
    horas_extras DOUBLE DEFAULT 0.0,
    plano_saude_desconto DOUBLE DEFAULT 0.0,
    
    -- Atributos Específicos PJ
    cnpj VARCHAR(18) DEFAULT NULL
);
