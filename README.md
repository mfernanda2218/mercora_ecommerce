# Mercora — E-commerce

E-commerce de portfólio com catálogo de produtos, carrinho, checkout, pedidos,
área do cliente e painel administrativo. Monólito modular: API REST em
Spring Boot + frontend em Angular, persistência em PostgreSQL com migrations
versionadas via Flyway.

## Stack

**Backend** (`ecommerce/ecommerce-api`)

- Java 21, Spring Boot 4.1
- Spring Web (REST API), Spring Data JPA / Hibernate
- Spring Security + JWT (autenticação stateless)
- Bean Validation, Lombok, Maven
- PostgreSQL + Flyway

**Frontend** (`ecommerce/ecommerce-app`)

- Angular 21, TypeScript, SCSS
- Angular Router com guards (`authGuard`, `adminGuard`)
- Reactive Forms, RxJS, HTTP Interceptors
- Vitest (testes unitários)

**Infraestrutura**

- Git + GitHub
- GitHub Actions (CI: `mvn test` e `ng test`/`ng build` a cada push/PR na `main`)
- Sem Docker — execução local direta

## Funcionalidades

- **Catálogo**: listagem e detalhe de produtos e categorias (público)
- **Autenticação**: registro e login com JWT; roles `ROLE_CUSTOMER` e `ROLE_ADMIN`
- **Carrinho**: adicionar, atualizar quantidade e remover itens
- **Checkout**: endereço de entrega, opções de frete (Padrão/Express/Retirada) e
  pagamento simulado (PIX, boleto, cartão de crédito)
- **Pedidos**: criação com recálculo de totais no servidor, baixa de estoque,
  listagem e detalhe na área do cliente
- **Área do cliente** (`/account`): dashboard com estatísticas, perfil,
  endereços e pedidos
- **Admin** (`/admin`, apenas `ROLE_ADMIN`): dashboard com faturamento, ticket
  médio, top produtos, estoque baixo e pedidos por status; CRUD de produtos e
  categorias; gestão de pedidos (troca de status) e listagem de usuários

### Pagamento simulado

O pagamento não é integrado a gateway real. Regras de simulação:

- PIX e boleto: sempre aprovados
- Cartão de crédito: aprovado, **exceto** se o número terminar em `0000`
  (simula recusa)
- Pedido recusado fica com status `PAYMENT_FAILED`, sem baixa de estoque

## Estrutura

```text
mercora_ecommerce/
├── ecommerce/
│   ├── ecommerce-api/          # API Spring Boot
│   │   └── src/main/java/com/mercora/ecommerce/
│   │       ├── addresses/      # Endereços do cliente
│   │       ├── admin/          # Dashboard e gestão admin
│   │       ├── auth/           # Login e registro (JWT)
│   │       ├── cart/           # Carrinho de compras
│   │       ├── categories/     # Categorias
│   │       ├── checkout/       # Resumo e frete do checkout
│   │       ├── orders/         # Pedidos e itens
│   │       ├── payments/       # Pagamento simulado
│   │       ├── products/       # Produtos e imagens
│   │       ├── reviews/        # (estrutura reservada)
│   │       ├── security/       # JWT, filtro e configuração de segurança
│   │       └── users/          # Usuários e roles
│   │   └── src/main/resources/db/migration/  # Flyway V1–V5
│   └── ecommerce-app/          # Frontend Angular
│       └── src/app/
│           ├── core/           # models, services, guards, interceptors
│           └── features/       # auth, products, cart, checkout, orders,
│                               # account, admin
├── .github/workflows/ci.yml    # Pipeline de CI
└── nootas.md                   # Roadmap do projeto (não versionado)
```

## Pré-requisitos

- JDK 21+
- Maven 3.9+
- Node.js 22+ e npm 11+
- PostgreSQL rodando localmente com banco `ecommerce`

## Como executar

### 1. Banco de dados

Crie o banco (se ainda não existir):

```sql
CREATE DATABASE ecommerce;
```

O Flyway aplica as migrations `V1`–`V5` automaticamente na primeira subida da API.

### 2. Backend

```bash
cd ecommerce/ecommerce-api
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

As credenciais do datasource ficam em `src/main/resources/application.properties`
(`postgres`/`postgres` por padrão). Para usar outra senha **sem versionar
segredos**, crie `src/main/resources/application-local.properties` (já
ignorado pelo Git) com:

```properties
spring.datasource.password=SUA_SENHA
```

e rode com o profile `local`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

#### Neon (PostgreSQL gerenciado)

O projeto está ligado ao Neon (`neon.ts` na raiz). `neon env pull` /
`neon deploy` gravam `DATABASE_URL` e `DATABASE_URL_UNPOOLED` em `.env.local`
(ignorado pelo Git). Se essas variáveis existirem — como env vars ou no
`.env.local` da raiz ou da API — a API deriva datasource e Flyway delas
automaticamente (pooler para queries, conexão direta para migrations), sem
precisar de profile nem alterar `application.properties`.

##### Ambientes: branches separados

Recomendado manter um branch Neon por ambiente:

- **`development`** — usado no desenvolvimento local. Para apontar o
  `.env.local` para ele:

  ```bash
  neon env pull --branch development   # sobrescreve .env.local
  ```

- **`production`** — usado pelo Render. As credenciais **não** ficam em
  arquivo: cadastre `DATABASE_URL` e `DATABASE_URL_UNPOOLED` desse branch
  diretamente nas Environment Variables do serviço no painel do Render
  (copie os valores em Neon Console → Connect, ou rode
  `neon env pull --branch production` e copie sem commitar o arquivo).

Sem `DATABASE_URL` configurada, a API cai no Postgres local de
`application.properties` (ou na senha de `application-local.properties`
com o profile `local`).

##### Outras variáveis de ambiente

| Variável | Onde | Obrigatória | Descrição |
|---|---|---|---|
| `DATABASE_URL` | Render / `.env.local` | sim (Neon) | Conexão pooler do branch do ambiente |
| `DATABASE_URL_UNPOOLED` | Render / `.env.local` | sim (Neon) | Conexão direta, usada pelo Flyway |
| `ECOMMERCE_APP_JWTSECRET` | Render / shell local | **sim** | Segredo JWT em **Base64** (`openssl rand -base64 64`). Sem ele a API não sobe. Use valores diferentes por ambiente. |
| `MERCORA_SEED_ENABLED` | Render | recomendada | `false` em produção para não inserir os dados fictícios |
| `SPRING_JPA_SHOW_SQL` | Render | recomendada | `false` em produção para silenciar o log de SQL |
| `PORT` | Render | não | Injetada automaticamente pelo Render |

> O segredo JWT **não** é versionado nem tem valor padrão: a aplicação
> falha na inicialização se `ecommerce.app.jwtSecret` não estiver definida.

### 3. Frontend

Em outro terminal:

```bash
cd ecommerce/ecommerce-app
npm install   # primeira vez
npm start     # ou: ng serve
```

O app sobe em `http://localhost:4200` e faz proxy de `/api` para
`localhost:8080` (configurado em `proxy.conf.json`).

### 4. Acesso administrativo

Para acessar `/admin`, o usuário precisa da role `ROLE_ADMIN`. Após criar um
usuário pelo cadastro, promova-o no banco:

```sql
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'seu@email.com' AND r.name = 'ROLE_ADMIN';
```

(confirme os nomes das tabelas/colunas em `V1__init.sql` se necessário)

## Dados de demonstração (seed)

A API popula o banco automaticamente na primeira inicialização com uma loja fictícia
(4 categorias, 24 produtos, 9 usuários, ~11 endereços e 15 pedidos históricos).
A seed é **idempotente**: executadas novas vezes não duplicam registros e dados
cadastrados manualmente nunca são sobrescritos.

Credenciais de demonstração (senha `mercora123` para todas):

| Perfil | E-mail |
|---|---|
| Administrador | `admin@mercora.com` |
| Clientes | `ana.souza@`, `bruno.lima@`, `carla.mendes@`, `diego.ferreira@`, `elisa.rocha@`, `felipe.alves@`, `gabriela.pinto@`, `henrique.cardoso@` — todos `@mercora.com` |

Para desativar a seed, defina `mercora.seed.enabled=false` nas propriedades da API
(ex.: `-Dmercora.seed.enabled=false` ou variável de ambiente `MERCORA_SEED_ENABLED=false`).

## Testes

```bash
# Backend (17 testes unitários de services/regras de negócio)
cd ecommerce/ecommerce-api
mvn test

# Com profile local (necessário para o contextLoads conectar no seu Postgres)
SPRING_PROFILES_ACTIVE=local mvn test   # Linux/macOS/Git Bash
$env:SPRING_PROFILES_ACTIVE="local"; mvn test   # PowerShell

# Frontend (52 testes)
cd ecommerce/ecommerce-app
npx ng test --watch=false
```

## CI

O workflow `.github/workflows/ci.yml` roda em push/PR para `main`:

- **backend**: `mvn -B test` com serviço PostgreSQL do runner
- **frontend**: `npm ci`, `ng test --watch=false` e `npm run build`

## Convenções

- Commits em Conventional Commits, em português (ex.: `feat(api): ...`,
  `feat(app): ...`, `test(app): ...`, `ci: ...`)
- Backend organizado em pacotes por domínio (`orders`, `payments`,
  `checkout`, `admin`, ...)
- Frontend organizado por feature em `src/app/features/`
