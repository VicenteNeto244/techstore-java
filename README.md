# TechStore Java

API REST de e-commerce em **Java 21 + Spring Boot + PostgreSQL**, com autenticação JWT.

Este projeto é a migração para Java do TechStore em Node.js (Express + Prisma), criado como projeto final
do curso Full Stack da Digital College. O objetivo é manter as regras de negócio e melhorar a arquitetura,
a segurança e a qualidade do código.

## Tecnologias

- Java 21
- Spring Boot (Web, Data JPA, Validation, Security)
- JWT (jjwt) e BCrypt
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

### Variáveis de ambiente

Veja o `.env.example`. Nenhuma senha ou chave fica escrita no código.

| Variável | Para que serve |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com o banco (os padrões funcionam com o `docker-compose.yml`) |
| `JWT_SECRET` | Chave de assinatura dos tokens (mínimo 32 caracteres). Obrigatória em produção |
| `JWT_EXPIRACAO_MINUTOS` | Validade do token (padrão: 120) |
| `ADMIN_EMAIL`, `ADMIN_SENHA` | Se definidos, criam o primeiro usuário ADMIN na inicialização |

Exemplo no PowerShell, para rodar já com um admin:

```powershell
$env:ADMIN_EMAIL="admin@techstore.com"; $env:ADMIN_SENHA="uma-senha-forte"; .\mvnw spring-boot:run
```

## Autenticação e permissões

1. `POST /api/auth/registrar` cria um usuário (sempre com o papel `USER`).
2. `POST /api/auth/login` devolve um token JWT.
3. As próximas requisições enviam o cabeçalho `Authorization: Bearer {token}`.
4. `GET /api/auth/eu` devolve o usuário dono do token.

| Rota | Quem acessa |
|---|---|
| `POST /api/auth/registrar`, `POST /api/auth/login` | Público |
| `GET` em produtos, categorias, subcategorias e formas de pagamento | Público |
| `POST`, `PUT` e `DELETE` nesses mesmos recursos | Somente `ADMIN` |
| Demais rotas | Usuário autenticado |

## Endpoints do catálogo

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
| Sem token, token inválido ou login errado | 401 |
| Token válido, mas sem permissão (ex.: USER tentando criar produto) | 403 |
| Regra de negócio violada (ex.: estoque insuficiente, cartão vencido) | 400 |
| Registro não encontrado | 404 |
| E-mail já cadastrado, ou exclusão de registro em uso | 409 |

## Conta do usuário

Todas as rotas abaixo exigem login. Elas usam sempre o usuário dono do token (não há id de usuário na URL),
então ninguém consegue ler ou alterar dados de outra pessoa.

| Recurso | Rotas |
|---|---|
| Perfil | `GET /api/me`, `PUT /api/me`, `PUT /api/me/senha` |
| Endereços | `GET`, `POST`, `PUT /{id}`, `DELETE /{id}` em `/api/me/enderecos` |
| Cartões salvos | `GET`, `POST`, `DELETE /{id}` em `/api/me/cartoes` |
| Favoritos | `GET /api/me/favoritos`, `PUT /{produtoId}`, `DELETE /{produtoId}` |
| Carrinho | `GET /api/me/carrinho`, `PUT /itens/{produtoId}`, `DELETE /itens/{produtoId}`, `DELETE /api/me/carrinho` |
| Pedidos | `POST /api/me/pedidos` cria um pedido a partir do carrinho |

Regras de negócio:

- Endereço ou cartão de outro usuário responde 404, igual a um id que não existe
- Cartões guardam só bandeira, validade e os 4 últimos dígitos: o número completo e o CVV nunca chegam à API
- Cartão vencido é recusado (400)
- Trocar a senha exige a senha atual
- O carrinho recusa quantidade acima do estoque (400) e calcula subtotais e total no servidor
- O checkout recebe somente os ids da forma de pagamento e do endereço; preços e total são obtidos/calculados no servidor e o estoque é deduzido atomicamente na mesma transação do pedido
- Se o estoque não for suficiente, o checkout responde 400 com `Estoque insuficiente. Disponível: N.`; falhas na criação do pedido revertem a baixa de estoque
- Favoritar e desfavoritar são idempotentes: repetir a chamada não gera erro nem duplicata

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
A segurança fica no pacote `security`: filtro JWT, regras de acesso e tratamento de 401/403.

## Melhorias em relação à versão Node.js

- Rotas de escrita protegidas por perfil (`USER` e `ADMIN`), em vez de abertas
- Senhas com BCrypt, token JWT assinado e cadastro que nunca aceita o papel vindo do cliente
- Estoque em uma única coluna (`quantidade_estoque`), sem duplicar a informação em duas tabelas
- Preço do produto guardado em cada item do pedido (`preco_unitario`)
- Restrições no banco: preço e estoque não negativos, e-mail único, favorito e item de carrinho sem duplicidade
- Validação dos dados de entrada e tratamento global de erros
- Planejado: total do pedido calculado no servidor e baixa de estoque em transação

## Roteiro

- [x] 1. Base do projeto, migration e entidades JPA
- [x] 2. CRUD de catálogo (categorias, subcategorias, produtos, formas de pagamento)
- [x] 3. Autenticação com JWT e perfis USER/ADMIN
- [x] 4. Conta do usuário (perfil, endereços, cartões, favoritos, carrinho)
- [ ] 5. Pedidos com cálculo de total e controle de estoque
- [ ] 6. Dashboard do administrador
- [ ] 7. Swagger, Dockerfile e deploy
