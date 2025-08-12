-- Ajuste da tabela 'clientes' para compatibilidade com o sistema Java
-- Execute este script no MySQL Workbench conectado ao banco correto

-- Adiciona coluna 'cpf' se não existir
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS cpf VARCHAR(20);

-- Adiciona coluna 'telefone' se não existir
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS telefone VARCHAR(20);

-- Adiciona coluna 'endereco' se não existir
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS endereco VARCHAR(255);

-- Adiciona coluna 'status' se não existir
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS status ENUM('ativo', 'inativo') DEFAULT 'ativo';

-- Ajusta tipos das colunas principais (opcional, só executa se necessário)
-- ALTER TABLE clientes MODIFY nome VARCHAR(100) NOT NULL;
-- ALTER TABLE clientes MODIFY email VARCHAR(100) UNIQUE; 