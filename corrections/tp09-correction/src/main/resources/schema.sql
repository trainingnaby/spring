-- Tables métier (idempotent : exécuté à chaque démarrage). Les tables BATCH_* sont créées par Spring Batch.
CREATE TABLE IF NOT EXISTS DUPLICATA (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_fiscal VARCHAR(50) NOT NULL,
    montant       INT,
    annee         INT,
    pdf_url       VARCHAR(255)
);

