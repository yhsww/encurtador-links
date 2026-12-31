CREATE TABLE link(
    codigo VARCHAR(10) PRIMARY KEY,
    url_original TEXT NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT now()
);