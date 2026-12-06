-- =====================================================================
--  V3 — Fase 3: as três formas de comprar
--  Planos, assinaturas, Monte sua caixa, presentes, pedidos e pagamentos.
-- =====================================================================

-- ------------------------------------------------------------ planos
CREATE TABLE plano (
    id                 BIGINT         NOT NULL AUTO_INCREMENT,
    nome               VARCHAR(60)    NOT NULL,
    quantidade_pacotes INT            NOT NULL,
    preco_mensal       DECIMAL(10, 2) NOT NULL,
    descricao          VARCHAR(500)   NULL,
    ativo              BOOLEAN        NOT NULL DEFAULT TRUE,
    criado_em          DATETIME(6)    NOT NULL,
    atualizado_em      DATETIME(6)    NULL,
    CONSTRAINT pk_plano PRIMARY KEY (id),
    CONSTRAINT uk_plano_nome UNIQUE (nome),
    CONSTRAINT ck_plano_pacotes CHECK (quantidade_pacotes BETWEEN 1 AND 6),
    CONSTRAINT ck_plano_preco CHECK (preco_mensal > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ------------------------------------------------------------ assinaturas
CREATE TABLE assinatura (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    cliente_id        BIGINT         NOT NULL,
    plano_id          BIGINT         NOT NULL,
    moagem            VARCHAR(20)    NOT NULL,
    endereco_id       BIGINT         NOT NULL,
    status            VARCHAR(30)    NOT NULL,
    origem            VARCHAR(20)    NOT NULL,
    valor_mensal      DECIMAL(10, 2) NOT NULL,
    proxima_renovacao DATE           NOT NULL,
    pular_proximo_mes BOOLEAN        NOT NULL DEFAULT FALSE,
    pausada_ate       DATE           NULL,
    meses_restantes   INT            NULL,
    criada_em         DATETIME(6)    NOT NULL,
    atualizado_em     DATETIME(6)    NULL,
    cancelada_em      DATETIME(6)    NULL,
    CONSTRAINT pk_assinatura PRIMARY KEY (id),
    CONSTRAINT fk_assinatura_cliente FOREIGN KEY (cliente_id) REFERENCES usuario (id),
    CONSTRAINT fk_assinatura_plano FOREIGN KEY (plano_id) REFERENCES plano (id),
    CONSTRAINT fk_assinatura_endereco FOREIGN KEY (endereco_id) REFERENCES endereco (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_assinatura_cliente ON assinatura (cliente_id);
CREATE INDEX ix_assinatura_renovacao ON assinatura (status, proxima_renovacao);

-- ------------------------------------------------------------ Monte sua caixa
CREATE TABLE caixa (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    cliente_id    BIGINT      NOT NULL,
    status        VARCHAR(20) NOT NULL,
    criado_em     DATETIME(6) NOT NULL,
    atualizado_em DATETIME(6) NULL,
    CONSTRAINT pk_caixa PRIMARY KEY (id),
    CONSTRAINT fk_caixa_cliente FOREIGN KEY (cliente_id) REFERENCES usuario (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_caixa_cliente_status ON caixa (cliente_id, status);

CREATE TABLE item_caixa (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    caixa_id   BIGINT      NOT NULL,
    cafe_id    BIGINT      NOT NULL,
    moagem     VARCHAR(20) NOT NULL,
    quantidade INT         NOT NULL,
    CONSTRAINT pk_item_caixa PRIMARY KEY (id),
    CONSTRAINT uk_item_caixa UNIQUE (caixa_id, cafe_id, moagem),
    CONSTRAINT fk_item_caixa_caixa FOREIGN KEY (caixa_id) REFERENCES caixa (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_caixa_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id),
    CONSTRAINT ck_item_caixa_quantidade CHECK (quantidade BETWEEN 1 AND 6)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ------------------------------------------------------------ presentes
CREATE TABLE presente (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    comprador_id      BIGINT         NOT NULL,
    plano_id          BIGINT         NOT NULL,
    meses             INT            NOT NULL,
    nome_presenteado  VARCHAR(120)   NOT NULL,
    email_presenteado VARCHAR(160)   NOT NULL,
    mensagem          VARCHAR(500)   NULL,
    codigo            VARCHAR(14)    NOT NULL,
    valor             DECIMAL(10, 2) NOT NULL,
    status            VARCHAR(30)    NOT NULL,
    validade_resgate  DATE           NULL,
    resgatado_por_id  BIGINT         NULL,
    resgatado_em      DATETIME(6)    NULL,
    criado_em         DATETIME(6)    NOT NULL,
    CONSTRAINT pk_presente PRIMARY KEY (id),
    CONSTRAINT uk_presente_codigo UNIQUE (codigo),
    CONSTRAINT fk_presente_comprador FOREIGN KEY (comprador_id) REFERENCES usuario (id),
    CONSTRAINT fk_presente_plano FOREIGN KEY (plano_id) REFERENCES plano (id),
    CONSTRAINT fk_presente_resgatado_por FOREIGN KEY (resgatado_por_id) REFERENCES usuario (id),
    CONSTRAINT ck_presente_meses CHECK (meses IN (3, 6, 12))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_presente_status_validade ON presente (status, validade_resgate);

-- ------------------------------------------------------------ pedidos
CREATE TABLE pedido (
    id                   BIGINT         NOT NULL AUTO_INCREMENT,
    cliente_id           BIGINT         NOT NULL,
    tipo                 VARCHAR(20)    NOT NULL,
    status               VARCHAR(30)    NOT NULL,
    assinatura_id        BIGINT         NULL,
    curadoria_id         BIGINT         NULL,
    entrega_destinatario VARCHAR(120)   NOT NULL,
    entrega_cep          VARCHAR(8)     NOT NULL,
    entrega_logradouro   VARCHAR(160)   NOT NULL,
    entrega_numero       VARCHAR(20)    NOT NULL,
    entrega_complemento  VARCHAR(80)    NULL,
    entrega_bairro       VARCHAR(80)    NOT NULL,
    entrega_cidade       VARCHAR(80)    NOT NULL,
    entrega_uf           VARCHAR(2)     NOT NULL,
    subtotal             DECIMAL(10, 2) NOT NULL,
    percentual_desconto  DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    desconto             DECIMAL(10, 2) NOT NULL DEFAULT 0,
    frete                DECIMAL(10, 2) NOT NULL DEFAULT 0,
    total                DECIMAL(10, 2) NOT NULL,
    codigo_rastreio      VARCHAR(40)    NULL,
    motivo_cancelamento  VARCHAR(300)   NULL,
    criado_em            DATETIME(6)    NOT NULL,
    pago_em              DATETIME(6)    NULL,
    enviado_em           DATETIME(6)    NULL,
    entregue_em          DATETIME(6)    NULL,
    cancelado_em         DATETIME(6)    NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (id),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES usuario (id),
    CONSTRAINT fk_pedido_assinatura FOREIGN KEY (assinatura_id) REFERENCES assinatura (id),
    CONSTRAINT fk_pedido_curadoria FOREIGN KEY (curadoria_id) REFERENCES curadoria (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_pedido_cliente ON pedido (cliente_id, criado_em);
CREATE INDEX ix_pedido_status ON pedido (status);

CREATE TABLE item_pedido (
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    pedido_id      BIGINT         NOT NULL,
    cafe_id        BIGINT         NOT NULL,
    quantidade     INT            NOT NULL,
    moagem         VARCHAR(20)    NOT NULL,
    preco_unitario DECIMAL(10, 2) NOT NULL,
    subtotal       DECIMAL(10, 2) NOT NULL,
    valor_comissao DECIMAL(10, 2) NOT NULL DEFAULT 0,
    valor_parceiro DECIMAL(10, 2) NOT NULL DEFAULT 0,
    CONSTRAINT pk_item_pedido PRIMARY KEY (id),
    CONSTRAINT fk_item_pedido_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_pedido_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_item_pedido_cafe ON item_pedido (cafe_id);

-- ------------------------------------------------------------ pagamentos (simulados)
CREATE TABLE pagamento (
    id              BIGINT         NOT NULL AUTO_INCREMENT,
    cliente_id      BIGINT         NOT NULL,
    tipo_referencia VARCHAR(20)    NOT NULL,
    referencia_id   BIGINT         NOT NULL,
    valor           DECIMAL(10, 2) NOT NULL,
    metodo          VARCHAR(20)    NOT NULL,
    status          VARCHAR(20)    NOT NULL,
    pago_em         DATETIME(6)    NULL,
    criado_em       DATETIME(6)    NOT NULL,
    CONSTRAINT pk_pagamento PRIMARY KEY (id),
    CONSTRAINT fk_pagamento_cliente FOREIGN KEY (cliente_id) REFERENCES usuario (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_pagamento_referencia ON pagamento (tipo_referencia, referencia_id);

-- ------------------------------------------------------------ planos iniciais (RN12)
INSERT INTO plano (nome, quantidade_pacotes, preco_mensal, descricao, ativo, criado_em) VALUES
('Descoberta', 1, 59.90, 'Um pacote da curadoria por mês. Ideal para quem está começando no café especial.', TRUE, NOW(6)),
('Ritual', 2, 109.90, 'Dois pacotes por mês: dá para comparar origens e descobrir o que você mais gosta.', TRUE, NOW(6)),
('Família', 4, 199.90, 'Quatro pacotes por mês, para a casa toda (ou para quem não vive sem café).', TRUE, NOW(6));
