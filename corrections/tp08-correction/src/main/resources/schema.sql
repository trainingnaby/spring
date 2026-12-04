CREATE TABLE IF NOT EXISTS duplicata (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_fiscal VARCHAR(20) NOT NULL,
    montant       INT,
    annee         INT
);
