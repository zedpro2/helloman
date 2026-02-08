-- V1__creazione_tabella_animali.sql

CREATE TABLE animali (
                         id BIGSERIAL PRIMARY KEY,
                         tipo VARCHAR(255) NOT NULL,
                         eta INTEGER,
                         peso REAL
);

-- Dati iniziali di prova (opzionale)
INSERT INTO animali (tipo, eta, peso) VALUES ('Cane', 5, 20.5);
INSERT INTO animali (tipo, eta, peso) VALUES ('Gatto', 3, 4.0);