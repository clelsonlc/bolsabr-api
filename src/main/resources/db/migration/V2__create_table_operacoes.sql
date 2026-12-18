CREATE TABLE operacoes (
                           id BIGINT NOT NULL AUTO_INCREMENT,
                           data_operacao DATE NOT NULL,
                           ticker VARCHAR(10) NOT NULL,
                           tipo_operacao VARCHAR(10) NOT NULL,
                           quantidade INT NOT NULL, -- na vida real deve ter parte fracionária para receber bonificações etc.
                           preco_unitario DECIMAL(15, 4) NOT NULL,
                           valor_taxas DECIMAL(15, 4) NOT NULL DEFAULT 0.0000, -- para simplificar a aula
                           PRIMARY KEY (id),
                           INDEX idx_operacoes_data_operacao (data_operacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
