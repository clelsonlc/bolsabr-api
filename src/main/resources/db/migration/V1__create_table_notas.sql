CREATE TABLE notas (
                       data_pregao DATE NOT NULL,
                       valor_total_taxas DECIMAL(15, 2) NOT NULL,
                       PRIMARY KEY (data_pregao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
