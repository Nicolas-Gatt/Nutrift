-- =============================================================================
-- SCRIPT DE INSERÇÃO DE DADOS DE TESTE (DML) - NUTRIFIT
-- =============================================================================

-- Limpeza prévia para evitar duplicidades
DELETE FROM meta;
DELETE FROM agendamento;
DELETE FROM treino;
DELETE FROM refeicao;
DELETE FROM plano_alimentar;
DELETE FROM usuario;

-- 1. Inserção de Usuários (Apenas o Administrador)
INSERT INTO usuario (id, nome, email, senha, telefone, data_nascimento, tipo_usuario, plano, peso_atual, altura, data_cadastro) VALUES
(1, 'Administrador NutriFit', 'admin@nutrifit.com', '$2a$10$lfV75V9XDV1lXikEouWJG.GK2pPtdwdj84Zp/7BJHFEWmlT1NUicS', '11955554444', '1990-01-01', 'ADMIN', 'Premium', 75.00, 1.75, CURRENT_TIMESTAMP);
