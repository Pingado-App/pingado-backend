-- =====================================================================
--  V6 — Avaliação dos cafés recebidos
--
--  O cliente dá uma nota de 1 a 5 para cada café da caixa que recebeu.
--  Uma avaliação por café em cada pedido (pode ser alterada depois).
-- =====================================================================

CREATE TABLE avaliacao_cafe (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    cliente_id    BIGINT       NOT NULL,
    cafe_id       BIGINT       NOT NULL,
    pedido_id     BIGINT       NOT NULL,
    nota          INT          NOT NULL,
    comentario    VARCHAR(500) NULL,
    criado_em     DATETIME(6)  NOT NULL,
    atualizado_em DATETIME(6)  NULL,
    CONSTRAINT pk_avaliacao_cafe PRIMARY KEY (id),
    CONSTRAINT uk_avaliacao_cafe_cliente_cafe_pedido UNIQUE (cliente_id, cafe_id, pedido_id),
    CONSTRAINT ck_avaliacao_cafe_nota CHECK (nota BETWEEN 1 AND 5),
    CONSTRAINT fk_avaliacao_cafe_cliente FOREIGN KEY (cliente_id) REFERENCES usuario (id),
    CONSTRAINT fk_avaliacao_cafe_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id),
    CONSTRAINT fk_avaliacao_cafe_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_avaliacao_cafe_cafe ON avaliacao_cafe (cafe_id);
