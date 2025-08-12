-- =====================================================
-- SISTEMA DE GERENCIAMENTO DE PRODUTOS - BD CURSOR
-- =====================================================

-- Criação do banco de dados
CREATE DATABASE IF NOT EXISTS bd_cursor;
USE bd_cursor;

-- Tabela de produtos
CREATE TABLE produtos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    preco DECIMAL(10,2) NOT NULL,
    quantidade_estoque INT NOT NULL DEFAULT 0,
    categoria VARCHAR(50),
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ativo', 'inativo') DEFAULT 'ativo'
);

-- Tabela de vendas
CREATE TABLE vendas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produto_id INT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    data_venda TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cliente_id INT,
    FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

-- Tabela de clientes
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    telefone VARCHAR(20),
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de análise de confiança
CREATE TABLE analise_confianca (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produto_id INT NOT NULL,
    score_confianca DECIMAL(3,2) NOT NULL,
    total_vendas INT NOT NULL,
    media_avaliacao DECIMAL(3,2),
    data_analise TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

-- Inserção de dados de exemplo
INSERT INTO produtos (nome, descricao, preco, quantidade_estoque, categoria) VALUES
('Notebook Dell Inspiron', 'Notebook 15" com Intel i5, 8GB RAM, 256GB SSD', 2999.99, 15, 'Eletrônicos'),
('Smartphone Samsung Galaxy', 'Smartphone 6.1" 128GB, 4GB RAM, Câmera 48MP', 1899.99, 25, 'Eletrônicos'),
('Mouse Gamer RGB', 'Mouse gamer com 6 botões, RGB customizável', 89.99, 50, 'Periféricos'),
('Teclado Mecânico', 'Teclado mecânico com switches blue, RGB', 299.99, 30, 'Periféricos'),
('Monitor LG 24"', 'Monitor LED 24" Full HD, HDMI, VGA', 599.99, 20, 'Eletrônicos');

INSERT INTO clientes (nome, email, telefone) VALUES
('João Silva', 'joao@email.com', '(11) 99999-1111'),
('Maria Santos', 'maria@email.com', '(11) 99999-2222'),
('Pedro Costa', 'pedro@email.com', '(11) 99999-3333'),
('Ana Oliveira', 'ana@email.com', '(11) 99999-4444'),
('Carlos Ferreira', 'carlos@email.com', '(11) 99999-5555');

INSERT INTO vendas (produto_id, quantidade, preco_unitario, cliente_id) VALUES
(1, 2, 2999.99, 1),
(2, 1, 1899.99, 2),
(3, 3, 89.99, 3),
(4, 1, 299.99, 4),
(5, 2, 599.99, 5),
(1, 1, 2999.99, 1),
(2, 2, 1899.99, 2);

-- =====================================================
-- PROCEDURES
-- =====================================================

-- Procedure para inserir produto com validação
DELIMITER //
CREATE PROCEDURE InserirProduto(
    IN p_nome VARCHAR(100),
    IN p_descricao TEXT,
    IN p_preco DECIMAL(10,2),
    IN p_quantidade INT,
    IN p_categoria VARCHAR(50),
    OUT p_resultado VARCHAR(100)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_resultado = 'Erro ao inserir produto';
    END;
    
    START TRANSACTION;
    
    IF p_preco <= 0 THEN
        SET p_resultado = 'Preço deve ser maior que zero';
        ROLLBACK;
    ELSEIF p_quantidade < 0 THEN
        SET p_resultado = 'Quantidade não pode ser negativa';
        ROLLBACK;
    ELSE
        INSERT INTO produtos (nome, descricao, preco, quantidade_estoque, categoria)
        VALUES (p_nome, p_descricao, p_preco, p_quantidade, p_categoria);
        
        SET p_resultado = 'Produto inserido com sucesso';
        COMMIT;
    END IF;
END //
DELIMITER ;

-- Procedure para atualizar estoque com transação
DELIMITER //
CREATE PROCEDURE AtualizarEstoque(
    IN p_produto_id INT,
    IN p_quantidade INT,
    OUT p_resultado VARCHAR(100)
)
BEGIN
    DECLARE estoque_atual INT;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_resultado = 'Erro ao atualizar estoque';
    END;
    
    START TRANSACTION;
    
    SELECT quantidade_estoque INTO estoque_atual 
    FROM produtos WHERE id = p_produto_id;
    
    IF estoque_atual IS NULL THEN
        SET p_resultado = 'Produto não encontrado';
        ROLLBACK;
    ELSEIF (estoque_atual + p_quantidade) < 0 THEN
        SET p_resultado = 'Estoque insuficiente';
        ROLLBACK;
    ELSE
        UPDATE produtos 
        SET quantidade_estoque = quantidade_estoque + p_quantidade
        WHERE id = p_produto_id;
        
        SET p_resultado = 'Estoque atualizado com sucesso';
        COMMIT;
    END IF;
END //
DELIMITER ;

-- Procedure para calcular análise de confiança usando CURSOR
DELIMITER //
CREATE PROCEDURE CalcularAnaliseConfianca()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE v_produto_id INT;
    DECLARE v_total_vendas INT;
    DECLARE v_score_confianca DECIMAL(3,2);
    DECLARE v_media_avaliacao DECIMAL(3,2);
    
    -- Cursor para percorrer todos os produtos
    DECLARE produto_cursor CURSOR FOR 
        SELECT id FROM produtos WHERE status = 'ativo';
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- Limpar análises anteriores
    DELETE FROM analise_confianca;
    
    OPEN produto_cursor;
    
    read_loop: LOOP
        FETCH produto_cursor INTO v_produto_id;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- Calcular total de vendas
        SELECT COALESCE(SUM(quantidade), 0) INTO v_total_vendas
        FROM vendas WHERE produto_id = v_produto_id;
        
        -- Calcular score de confiança baseado em vendas
        IF v_total_vendas > 10 THEN
            SET v_score_confianca = 0.95;
        ELSEIF v_total_vendas > 5 THEN
            SET v_score_confianca = 0.85;
        ELSEIF v_total_vendas > 0 THEN
            SET v_score_confianca = 0.70;
        ELSE
            SET v_score_confianca = 0.50;
        END IF;
        
        -- Simular média de avaliação
        SET v_media_avaliacao = 4.0 + (RAND() * 1.0);
        
        -- Inserir análise
        INSERT INTO analise_confianca (produto_id, score_confianca, total_vendas, media_avaliacao)
        VALUES (v_produto_id, v_score_confianca, v_total_vendas, v_media_avaliacao);
        
    END LOOP;
    
    CLOSE produto_cursor;
    
    SELECT 'Análise de confiança calculada com sucesso' AS resultado;
END //
DELIMITER ;

-- Procedure para estratégia de negócio
DELIMITER //
CREATE PROCEDURE GerarEstrategiaNegocio()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE v_produto_id INT;
    DECLARE v_nome VARCHAR(100);
    DECLARE v_score_confianca DECIMAL(3,2);
    DECLARE v_total_vendas INT;
    DECLARE v_estrategia VARCHAR(200);
    
    -- Cursor para análise de estratégia
    DECLARE estrategia_cursor CURSOR FOR 
        SELECT p.id, p.nome, ac.score_confianca, ac.total_vendas
        FROM produtos p
        JOIN analise_confianca ac ON p.id = ac.produto_id
        ORDER BY ac.score_confianca DESC;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- Criar tabela temporária para resultados
    DROP TEMPORARY TABLE IF EXISTS estrategias;
    CREATE TEMPORARY TABLE estrategias (
        produto_id INT,
        nome VARCHAR(100),
        estrategia VARCHAR(200)
    );
    
    OPEN estrategia_cursor;
    
    read_loop: LOOP
        FETCH estrategia_cursor INTO v_produto_id, v_nome, v_score_confianca, v_total_vendas;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- Definir estratégia baseada no score de confiança
        IF v_score_confianca >= 0.90 THEN
            SET v_estrategia = 'PRODUTO PREMIUM: Manter preço alto, focar em qualidade';
        ELSEIF v_score_confianca >= 0.80 THEN
            SET v_estrategia = 'PRODUTO ESTÁVEL: Manter estratégia atual, investir em marketing';
        ELSEIF v_score_confianca >= 0.70 THEN
            SET v_estrategia = 'PRODUTO EM CRESCIMENTO: Reduzir preço, aumentar estoque';
        ELSE
            SET v_estrategia = 'PRODUTO EM RISCO: Revisar estratégia, considerar descontinuação';
        END IF;
        
        INSERT INTO estrategias (produto_id, nome, estrategia)
        VALUES (v_produto_id, v_nome, v_estrategia);
        
    END LOOP;
    
    CLOSE estrategia_cursor;
    
    -- Retornar estratégias
    SELECT * FROM estrategias;
    
    DROP TEMPORARY TABLE estrategias;
END //
DELIMITER ;

-- =====================================================
-- TRIGGERS
-- =====================================================

-- Trigger para atualizar estoque após venda
DELIMITER //
CREATE TRIGGER after_venda_insert
AFTER INSERT ON vendas
FOR EACH ROW
BEGIN
    UPDATE produtos 
    SET quantidade_estoque = quantidade_estoque - NEW.quantidade
    WHERE id = NEW.produto_id;
END //
DELIMITER ;

-- Trigger para validar preço antes de inserir produto
DELIMITER //
CREATE TRIGGER before_produto_insert
BEFORE INSERT ON produtos
FOR EACH ROW
BEGIN
    IF NEW.preco <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Preço deve ser maior que zero';
    END IF;
END //
DELIMITER ;

-- =====================================================
-- VIEWS
-- =====================================================

-- View para relatório de produtos com análise
CREATE VIEW vw_produtos_analise AS
SELECT 
    p.id,
    p.nome,
    p.preco,
    p.quantidade_estoque,
    p.categoria,
    ac.score_confianca,
    ac.total_vendas,
    ac.media_avaliacao,
    CASE 
        WHEN ac.score_confianca >= 0.90 THEN 'ALTO'
        WHEN ac.score_confianca >= 0.80 THEN 'MÉDIO-ALTO'
        WHEN ac.score_confianca >= 0.70 THEN 'MÉDIO'
        ELSE 'BAIXO'
    END AS nivel_confianca
FROM produtos p
LEFT JOIN analise_confianca ac ON p.id = ac.produto_id
WHERE p.status = 'ativo';

-- View para relatório de vendas
CREATE VIEW vw_relatorio_vendas AS
SELECT 
    v.id,
    p.nome as produto,
    c.nome as cliente,
    v.quantidade,
    v.preco_unitario,
    (v.quantidade * v.preco_unitario) as valor_total,
    v.data_venda
FROM vendas v
JOIN produtos p ON v.produto_id = p.id
LEFT JOIN clientes c ON v.cliente_id = c.id;

-- =====================================================
-- FUNCTIONS
-- =====================================================

-- Function para calcular valor total em estoque
DELIMITER //
CREATE FUNCTION CalcularValorEstoque(p_categoria VARCHAR(50))
RETURNS DECIMAL(12,2)
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE valor_total DECIMAL(12,2);
    
    SELECT COALESCE(SUM(preco * quantidade_estoque), 0) INTO valor_total
    FROM produtos 
    WHERE categoria = p_categoria AND status = 'ativo';
    
    RETURN valor_total;
END //
DELIMITER ;

-- Function para obter nível de confiança
DELIMITER //
CREATE FUNCTION ObterNivelConfianca(p_produto_id INT)
RETURNS VARCHAR(20)
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE score DECIMAL(3,2);
    
    SELECT score_confianca INTO score
    FROM analise_confianca
    WHERE produto_id = p_produto_id;
    
    IF score IS NULL THEN
        RETURN 'NÃO AVALIADO';
    ELSEIF score >= 0.90 THEN
        RETURN 'EXCELENTE';
    ELSEIF score >= 0.80 THEN
        RETURN 'BOM';
    ELSEIF score >= 0.70 THEN
        RETURN 'REGULAR';
    ELSE
        RETURN 'BAIXO';
    END IF;
END //
DELIMITER ;

-- =====================================================
-- ÍNDICES PARA OTIMIZAÇÃO
-- =====================================================

CREATE INDEX idx_produtos_categoria ON produtos(categoria);
CREATE INDEX idx_produtos_status ON produtos(status);
CREATE INDEX idx_vendas_produto ON vendas(produto_id);
CREATE INDEX idx_vendas_data ON vendas(data_venda);
CREATE INDEX idx_analise_confianca_score ON analise_confianca(score_confianca);

-- =====================================================
-- DADOS DE EXEMPLO ADICIONAIS
-- =====================================================

-- Executar análise de confiança inicial
CALL CalcularAnaliseConfianca();

-- Mostrar dados inseridos
SELECT '=== PRODUTOS ===' AS info;
SELECT * FROM produtos;

SELECT '=== CLIENTES ===' AS info;
SELECT * FROM clientes;

SELECT '=== VENDAS ===' AS info;
SELECT * FROM vendas;

SELECT '=== ANÁLISE DE CONFIANÇA ===' AS info;
SELECT * FROM analise_confianca;

SELECT '=== RELATÓRIO DE PRODUTOS ===' AS info;
SELECT * FROM vw_produtos_analise; 