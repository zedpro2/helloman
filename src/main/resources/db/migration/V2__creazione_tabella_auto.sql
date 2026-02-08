-- V2__creazione_tabella_auto.sql

CREATE TABLE auto (
                      id BIGSERIAL PRIMARY KEY,
                      marca VARCHAR(255) NOT NULL,
                      modello VARCHAR(255) NOT NULL,
                      kilometri INTEGER
);

-- Dati iniziali di prova
INSERT INTO auto (marca, modello, kilometri) VALUES ('Fiat', 'Panda', 50000);
INSERT INTO auto (marca, modello, kilometri) VALUES ('Tesla', 'Model 3', 15000);