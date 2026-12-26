# TechStore Java

API REST de e-commerce em **Java 21 + Spring Boot + PostgreSQL**.

Este projeto é a migração para Java do [TechStore em Node.js](https://github.com/FS59-ALDEOTA/techstore)
(Express + Prisma), criado como projeto final do curso Full Stack da Digital College.
O objetivo é manter as regras de negócio e melhorar a arquitetura, a segurança e a qualidade do código.

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation)
- PostgreSQL 16
- Flyway (migrations)
- Docker Compose
- Lombok

## Como rodar

Pré-requisitos: JDK 21, Maven e Docker.

```bash
# 1. Subir o banco
docker compose up -d

# 2. Rodar a aplicação (cria as tabelas automaticamente via Flyway)
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Modelo do banco

```mermaid
erDiagram
    USUARIOS ||--o{ ENDERECOS_ENTREGA : possui
    USUARIOS ||--o{ CARTOES_SALVOS : possui
    USUARIOS ||--o{ FAVORITOS : marca
    USUARIOS ||--o{ CARRINHO_ITENS : tem
    USUARIOS ||--o{ PEDIDOS : realiza
    CATEGORIAS ||--o{ PRODUTOS : agrupa
    SUB_CATEGORIAS ||--o{ PRODUTOS : agrupa
    PRODUTOS ||--o{ FAVORITOS : e_favoritado
    PRODUTOS ||--o{ CARRINHO_ITENS : esta_em
    PRODUTOS ||--o{ ITENS_PEDIDO : vendido_em
    PEDIDOS ||--|{ ITENS_PEDIDO : contem
    FORMAS_PAGAMENTO ||--o{ PEDIDOS : paga
    ENDERECOS_ENTREGA ||--o{ PEDIDOS : entrega
```

## Melhorias em relação à versão Node.js

- Papéis de acesso (`USER` e `ADMIN`) em vez de um simples booleano
- Estoque em uma única coluna (`quantidade_estoque`), sem duplicar a informação em duas tabelas
- Preço do produto guardado em cada item do pedido (`preco_unitario`)
- Restrições no banco: preço e estoque não negativos, e-mail único, favorito e item de carrinho sem duplicidade
- Planejado: total do pedido calculado no servidor, baixa de estoque em transação, rotas de escrita protegidas por perfil, validação de entrada e tratamento global de erros

## Roteiro

- [x] 1. Base do projeto, migration e entidades JPA
- [ ] 2. CRUD de catálogo (categorias, subcategorias, produtos, formas de pagamento)
- [ ] 3. Autenticação com JWT e perfis USER/ADMIN
- [ ] 4. Conta do usuário (perfil, endereços, cartões, favoritos, carrinho)
- [ ] 5. Pedidos com cálculo de total e controle de estoque
- [ ] 6. Dashboard do administrador
- [ ] 7. Testes automatizados, Swagger, Dockerfile e deploy
