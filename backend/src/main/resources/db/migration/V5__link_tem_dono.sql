ALTER TABLE link ADD COLUMN usuario_id BIGINT
REFERENCES usuario(id);

CREATE INDEX idx_link_usuario ON link(usuario_id);