BEGIN;

CREATE TABLE IF NOT EXISTS rifas (
    id INTEGER PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    premio VARCHAR(255) NOT NULL,
    valor NUMERIC(38,2) NOT NULL,
    total_numeros INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS numeros (
    rifa_id INTEGER NOT NULL,
    numero INTEGER NOT NULL,
    status VARCHAR(255) NOT NULL,
    nome VARCHAR(255),
    whatsapp VARCHAR(255),
    reservado_em TIMESTAMP(6) WITH TIME ZONE,
    comprado_em TIMESTAMP(6) WITH TIME ZONE,
    PRIMARY KEY (rifa_id, numero)
);

CREATE TABLE IF NOT EXISTS sorteio_resultado (
    rifa_id INTEGER PRIMARY KEY,
    numero INTEGER,
    nome VARCHAR(255),
    whatsapp VARCHAR(255),
    data TIMESTAMP(6) WITH TIME ZONE
);

COMMIT;
