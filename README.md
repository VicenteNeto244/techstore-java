# TechStore Java

API REST de e-commerce em **Java 21 + Spring Boot + PostgreSQL**.

Este projeto é a migração para Java do TechStore em Node.js (Express + Prisma), criado como projeto final
do curso Full Stack da Digital College. O objetivo é manter as regras de negócio e melhorar a arquitetura,
a segurança e a qualidade do código.

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation)
- PostgreSQL 16
- Flyway (migrations)
- JUnit 5 e Mockito
- Docker Compose
- Lombok

## Como rodar

Pré-requisitos: JDK 21 e Docker (o Maven vem junto, pelo `mvnw`).

```bash
# 1. Subir o banco
docker compose up -d

# 2. Rodar a aplicação (cria as tabelas automaticamente via Flyway)
./mvnw spring-boot:run        # no Windows: .\mvnw spring-boot:run

# 3. Rodar os testes
./mvnw test
```

A API sobe em `http://localhost:8080`.

## Endpoints (catálogo)

| Recurso | Rota base |
|---|---|
| Categorias | `/api/categorias` |
| Subcategorias | `/api/subcategorias` |
| Produtos | `/api/produtos` (filtro opcional: `?categoriaId=1`) |
| Formas de pagamento | `/api/formas-pagamento` |

Cada recurso aceita `GET` (lista), `GET /{id}`, `POST`, `PUT /{id}` e `DELETE /{id}`.

Os erros seguem o padrão ProblemDetail (RFC 9457):

| Situação | Status |
|---|---|
| Dados inválidos no corpo da requisição | 400, com a lista de campos em `erros` |
| Registro não encontrado | 404 |
| Exclusão de registro em uso (ex.: categoria com produtos) | 409 |

Exemplo de criação de produto:

```json
{
  "nome": "Mouse Gamer",
  "preco": 129.90,
  "descricao": "Mouse com iluminação RGB",
  "quantidadeEstoque": 15,
  "categoriaId": 1,
  "subCategoriaId": 1
}
```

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

## Arquitetura

`Controller` (HTTP) → `Service` (regras de negócio e transações) → `Repository` (banco).
A API recebe e devolve DTOs (`records`), nunca as entidades JPA diretamente.

## Melhorias em relação à versão Node.js

- Papéis de acesso (`USER` e `ADMIN`) em vez de um simples booleano
- Estoque em uma única coluna (`quantidade_estoque`), sem duplicar a informação em duas tabelas
- Preço do produto guardado em cada item do pedido (`preco_unitario`)
- Restrições no banco: preço e estoque não negativos, e-mail único, favorito e item de carrinho sem duplicidade
- Validação dos dados de entrada e tratamento global de erros
- Planejado: total do pedido calculado no servidor, baixa de estoque em transação e rotas de escrita protegidas por perfil

## Roteiro

- [x] 1. Base do projeto, migration e entidades JPA
- [x] 2. CRUD de catálogo (categorias, subcategorias, produtos, formas de pagamento)
- [ ] 3. Autenticação com JWT e perfis USER/ADMIN
- [ ] 4. Conta do usuário (perfil, endereços, cartões, favoritos, carrinho)
- [ ] 5. Pedidos com cálculo de total e controle de estoque
- [ ] 6. Dashboard do administrador
- [ ] 7. Swagger, Dockerfile e deploy
