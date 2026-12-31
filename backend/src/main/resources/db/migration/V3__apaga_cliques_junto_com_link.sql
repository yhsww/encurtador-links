ALTER TABLE click DROP CONSTRAINT click_codigo_fkey; --avisa que vai alterar a tabela de cliques e remove uma restrição

ALTER TABLE click
    ADD CONSTRAINT click_codigo_fkey
    FOREIGN KEY (codigo) REFERENCES link(codigo)
    ON DELETE CASCADE;