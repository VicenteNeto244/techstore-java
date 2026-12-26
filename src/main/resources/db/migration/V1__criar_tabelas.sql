-- Migration inicial: equivale ao prisma/schema.prisma do projeto em Node.js,
-- com algumas melhorias (ver README).

CREATE TABLE categorias (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    descricao  VARCHAR(255)
);

CREATE TABLE sub_categorias (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    descricao  VARCHAR(255)
);

CREATE TABLE formas_pagamento (
    id    BIGSERIAL PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL
);

CREATE TABLE produtos (
    id                  BIGSERIAL PRIMARY KEY,
    nome                VARCHAR(100)   NOT NULL,
    preco               NUMERIC(10, 2) NOT NULL CHECK (preco >= 0),
    descricao           VARCHAR(255),
    tamanho             VARCHAR(50),
    cor                 VARCHAR(50),
    codigo_barras       VARCHAR(50),
    imagem_url          VARCHAR(255),
    quantidade_estoque  INTEGER        NOT NULL DEFAULT 0 CHECK (quantidade_estoque >= 0),
    categoria_id        BIGINT         NOT NULL REFERENCES categorias (id),
    sub_categoria_id    BIGINT         NOT NULL REFERENCES sub_categorias (id)
);

CREATE TABLE usuarios (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(100) NOT NULL,
    email            VARCHAR(100) NOT NULL UNIQUE,
    senha            VARCHAR(255) NOT NULL,
    cpf              VARCHAR(14)  NOT NULL,
    data_nascimento  DATE         NOT NULL,
    telefone         VARCHAR(20)  NOT NULL,
    genero           VARCHAR(20),
    papel            VARCHAR(20)  NOT NULL DEFAULT 'USER' CHECK (papel IN ('USER', 'ADMIN'))
);

CREATE TABLE enderecos_entrega (
    id           BIGSERIAL PRIMARY KEY,
    usuario_id   BIGINT       NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    cep          VARCHAR(10)  NOT NULL,
    cidade       VARCHAR(100) NOT NULL,
    rua          VARCHAR(100) NOT NULL,
    numero       VARCHAR(20)  NOT NULL,
    complemento  VARCHAR(100),
    bairro       VARCHAR(100),
    estado       VARCHAR(50)
);

CREATE TABLE cartoes_salvos (
    id              BIGSERIAL PRIMARY KEY,
    usuario_id      BIGINT       NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    nome_titular    VARCHAR(100) NOT NULL,
    bandeira        VARCHAR(30)  NOT NULL,
    ultimos_quatro  VARCHAR(4)   NOT NULL,
    validade_mes    INTEGER      NOT NULL CHECK (validade_mes BETWEEN 1 AND 12),
    validade_ano    INTEGER      NOT NULL,
    criado_em       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE favoritos (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    produto_id  BIGINT NOT NULL REFERENCES produtos (id) ON DELETE CASCADE,
    UNIQUE (usuario_id, produto_id)
);

CREATE TABLE carrinho_itens (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT  NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    produto_id  BIGINT  NOT NULL REFERENCES produtos (id) ON DELETE CASCADE,
    quantidade  INTEGER NOT NULL DEFAULT 1 CHECK (quantidade > 0),
    UNIQUE (usuario_id, produto_id)
);

CREATE TABLE pedidos (
    id                   BIGSERIAL PRIMARY KEY,
    usuario_id           BIGINT         NOT NULL REFERENCES usuarios (id),
    forma_pagamento_id   BIGINT         NOT NULL REFERENCES formas_pagamento (id),
    endereco_entrega_id  BIGINT         NOT NULL REFERENCES enderecos_entrega (id),
    status               VARCHAR(30)    NOT NULL DEFAULT 'PENDENTE'
                         CHECK (status IN ('PENDENTE', 'PAGO', 'ENVIADO', 'ENTREGUE', 'CANCELADO')),
    valor_total          NUMERIC(12, 2) NOT NULL CHECK (valor_total >= 0),
    criado_em            TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE itens_pedido (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT         NOT NULL REFERENCES pedidos (id) ON DELETE CASCADE,
    produto_id      BIGINT         NOT NULL REFERENCES produtos (id),
    quantidade      INTEGER        NOT NULL CHECK (quantidade > 0),
    preco_unitario  NUMERIC(10, 2) NOT NULL CHECK (preco_unitario >= 0)
);

CREATE INDEX idx_produtos_categoria ON produtos (categoria_id);
CREATE INDEX idx_pedidos_usuario    ON pedidos (usuario_id);
CREATE INDEX idx_pedidos_criado_em  ON pedidos (criado_em);
CREATE INDEX idx_itens_pedido       ON itens_pedido (pedido_id);
