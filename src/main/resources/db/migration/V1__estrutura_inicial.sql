-- =====================================================================
--  V1 — Estrutura inicial do Pingado
--  Fases 1 e 2: usuários e autenticação, origem (regiões e fazendas),
--  cafés e curadoria.
--
--  Regra de ouro do Flyway: NUNCA edite um script que já rodou.
--  Mudanças futuras entram em novos arquivos (V3__..., V4__...).
-- =====================================================================

-- ------------------------------------------------------------ usuários
CREATE TABLE usuario (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL,
    senha         VARCHAR(100) NOT NULL,
    telefone      VARCHAR(20)  NULL,
    perfil        VARCHAR(20)  NOT NULL,
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     DATETIME(6)  NOT NULL,
    atualizado_em DATETIME(6)  NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('CLIENTE', 'PARCEIRO', 'ADMIN'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE endereco (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id  BIGINT       NOT NULL,
    apelido     VARCHAR(60)  NULL,
    cep         VARCHAR(8)   NOT NULL,
    logradouro  VARCHAR(160) NOT NULL,
    numero      VARCHAR(20)  NOT NULL,
    complemento VARCHAR(80)  NULL,
    bairro      VARCHAR(80)  NOT NULL,
    cidade      VARCHAR(80)  NOT NULL,
    uf          VARCHAR(2)   NOT NULL,
    principal   BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_endereco PRIMARY KEY (id),
    CONSTRAINT fk_endereco_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_endereco_usuario ON endereco (usuario_id);

-- ------------------------------------------------------------ autenticação
CREATE TABLE refresh_token (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT       NOT NULL,
    token      VARCHAR(100) NOT NULL,
    expira_em  DATETIME(6)  NOT NULL,
    revogado   BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em  DATETIME(6)  NOT NULL,
    CONSTRAINT pk_refresh_token PRIMARY KEY (id),
    CONSTRAINT uk_refresh_token_token UNIQUE (token),
    CONSTRAINT fk_refresh_token_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_refresh_token_usuario ON refresh_token (usuario_id);

CREATE TABLE token_recuperacao_senha (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT       NOT NULL,
    token      VARCHAR(100) NOT NULL,
    expira_em  DATETIME(6)  NOT NULL,
    usado      BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em  DATETIME(6)  NOT NULL,
    CONSTRAINT pk_token_recuperacao_senha PRIMARY KEY (id),
    CONSTRAINT uk_token_recuperacao_token UNIQUE (token),
    CONSTRAINT fk_token_recuperacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ------------------------------------------------------------ origem
CREATE TABLE regiao (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(100) NOT NULL,
    estado         VARCHAR(2)   NOT NULL,
    descricao      TEXT         NULL,
    altitude_media INT          NULL,
    CONSTRAINT pk_regiao PRIMARY KEY (id),
    CONSTRAINT uk_regiao_nome UNIQUE (nome)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE fazenda (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    nome                VARCHAR(120)  NOT NULL,
    slug                VARCHAR(140)  NOT NULL,
    regiao_id           BIGINT        NOT NULL,
    cidade              VARCHAR(80)   NOT NULL,
    produtor            VARCHAR(120)  NULL,
    historia            TEXT          NULL,
    ano_fundacao        INT           NULL,
    foto_url            VARCHAR(255)  NULL,
    parceiro_id         BIGINT        NULL,
    status_parceria     VARCHAR(20)   NOT NULL,
    percentual_comissao DECIMAL(5, 2) NOT NULL DEFAULT 20.00,
    criado_em           DATETIME(6)   NOT NULL,
    atualizado_em       DATETIME(6)   NULL,
    CONSTRAINT pk_fazenda PRIMARY KEY (id),
    CONSTRAINT uk_fazenda_slug UNIQUE (slug),
    CONSTRAINT uk_fazenda_parceiro UNIQUE (parceiro_id),
    CONSTRAINT fk_fazenda_regiao FOREIGN KEY (regiao_id) REFERENCES regiao (id),
    CONSTRAINT fk_fazenda_parceiro FOREIGN KEY (parceiro_id) REFERENCES usuario (id),
    CONSTRAINT ck_fazenda_status CHECK (status_parceria IN ('PENDENTE', 'ATIVA', 'SUSPENSA')),
    CONSTRAINT ck_fazenda_comissao CHECK (percentual_comissao BETWEEN 0 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_fazenda_status ON fazenda (status_parceria);

-- ------------------------------------------------------------ cafés
CREATE TABLE nota_sensorial (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(60) NOT NULL,
    categoria VARCHAR(20) NOT NULL,
    CONSTRAINT pk_nota_sensorial PRIMARY KEY (id),
    CONSTRAINT uk_nota_sensorial_nome UNIQUE (nome)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE cafe (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    nome              VARCHAR(120)   NOT NULL,
    slug              VARCHAR(140)   NOT NULL,
    fazenda_id        BIGINT         NOT NULL,
    variedade         VARCHAR(80)    NOT NULL,
    processo          VARCHAR(20)    NOT NULL,
    nivel_torra       VARCHAR(20)    NOT NULL,
    pontuacao_sca     DECIMAL(4, 1)  NULL,
    altitude          INT            NULL,
    safra             VARCHAR(9)     NULL,
    descricao         TEXT           NOT NULL,
    preco_pacote      DECIMAL(10, 2) NOT NULL,
    peso_gramas       INT            NOT NULL DEFAULT 250,
    estoque           INT            NOT NULL DEFAULT 0,
    docura            INT            NOT NULL,
    acidez            INT            NOT NULL,
    corpo             INT            NOT NULL,
    tipo              VARCHAR(20)    NOT NULL,
    status            VARCHAR(30)    NOT NULL,
    motivo_reprovacao VARCHAR(500)   NULL,
    criado_em         DATETIME(6)    NOT NULL,
    atualizado_em     DATETIME(6)    NULL,
    CONSTRAINT pk_cafe PRIMARY KEY (id),
    CONSTRAINT uk_cafe_slug UNIQUE (slug),
    CONSTRAINT fk_cafe_fazenda FOREIGN KEY (fazenda_id) REFERENCES fazenda (id),
    CONSTRAINT ck_cafe_estoque CHECK (estoque >= 0),
    CONSTRAINT ck_cafe_preco CHECK (preco_pacote > 0),
    CONSTRAINT ck_cafe_perfil CHECK (docura BETWEEN 1 AND 5 AND acidez BETWEEN 1 AND 5 AND corpo BETWEEN 1 AND 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX ix_cafe_status ON cafe (status);
CREATE INDEX ix_cafe_fazenda ON cafe (fazenda_id);

CREATE TABLE cafe_nota_sensorial (
    cafe_id           BIGINT NOT NULL,
    nota_sensorial_id BIGINT NOT NULL,
    CONSTRAINT pk_cafe_nota_sensorial PRIMARY KEY (cafe_id, nota_sensorial_id),
    CONSTRAINT fk_cns_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id) ON DELETE CASCADE,
    CONSTRAINT fk_cns_nota FOREIGN KEY (nota_sensorial_id) REFERENCES nota_sensorial (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE cafe_foto (
    cafe_id BIGINT       NOT NULL,
    ordem   INT          NOT NULL,
    url     VARCHAR(255) NOT NULL,
    CONSTRAINT pk_cafe_foto PRIMARY KEY (cafe_id, ordem),
    CONSTRAINT fk_cafe_foto_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ------------------------------------------------------------ curadoria
CREATE TABLE curadoria (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    mes_referencia  VARCHAR(7)   NOT NULL,
    tema            VARCHAR(120) NOT NULL,
    texto_curador   TEXT         NOT NULL,
    imagem_capa_url VARCHAR(255) NULL,
    status          VARCHAR(20)  NOT NULL,
    publicada_em    DATETIME(6)  NULL,
    criado_em       DATETIME(6)  NOT NULL,
    atualizado_em   DATETIME(6)  NULL,
    CONSTRAINT pk_curadoria PRIMARY KEY (id),
    CONSTRAINT uk_curadoria_mes UNIQUE (mes_referencia)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE curadoria_cafe (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    curadoria_id BIGINT NOT NULL,
    cafe_id      BIGINT NOT NULL,
    ordem        INT    NOT NULL,
    CONSTRAINT pk_curadoria_cafe PRIMARY KEY (id),
    CONSTRAINT uk_curadoria_cafe UNIQUE (curadoria_id, cafe_id),
    CONSTRAINT fk_curadoria_cafe_curadoria FOREIGN KEY (curadoria_id) REFERENCES curadoria (id) ON DELETE CASCADE,
    CONSTRAINT fk_curadoria_cafe_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE cafe_da_semana (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    cafe_id        BIGINT       NOT NULL,
    semana_inicio  DATE         NOT NULL,
    texto_destaque VARCHAR(500) NULL,
    criado_em      DATETIME(6)  NOT NULL,
    CONSTRAINT pk_cafe_da_semana PRIMARY KEY (id),
    CONSTRAINT uk_cafe_da_semana_semana UNIQUE (semana_inicio),
    CONSTRAINT fk_cafe_da_semana_cafe FOREIGN KEY (cafe_id) REFERENCES cafe (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
