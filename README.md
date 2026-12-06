# ☕ Pingado — Backend

API REST da **Pingado**, plataforma de cafés especiais brasileiros que **ensina enquanto vende**.
O cliente compra de três jeitos (Assinatura da Curadoria, Monte sua Caixa e Presente), e fazendas
parceiras vendem seus cafés pelo Pingado mediante aprovação e comissão.

> Projeto de estudo/portfólio. Todas as fazendas, pessoas e histórias são fictícias.

---

## 📦 Status das fases

| Fase | Conteúdo | Status |
|---|---|---|
| 1 | Base, segurança (JWT + refresh token), cadastro, login, recuperação de senha, endereços | ✅ |
| 2 | Origem (regiões e fazendas), parcerias, cafés (catálogo, aprovação), curadoria e café da semana | ✅ |
| 3 | Planos, assinaturas (renovação no dia 5), Monte sua caixa, presente, pedidos, pagamento simulado | ✅ |
| 4 | Quiz "Descubra seu café", avaliações, favoritos, guias de preparo, destaque pago, painéis | ⏳ |
| — | Docker / docker-compose | ⏳ |

---

## 🧰 Stack

- **Java 21** + **Spring Boot 3.5** (Maven)
- Spring Web, Data JPA (Hibernate), Security, Validation, Mail, Scheduling (rotinas agendadas)
- **JWT** (jjwt) + refresh token salvo no banco
- **MySQL 8** + **Flyway** (versionamento do banco)
- **springdoc-openapi** (Swagger UI)
- Lombok, JUnit 5, Mockito, AssertJ

---

## 🗂️ Estrutura (por domínio)

```
src/main/java/br/com/pingado
├── PingadoApplication.java
├── compartilhado/          → o que todos os domínios usam
│   ├── config/             → propriedades, Swagger, relógio, admin inicial
│   ├── seguranca/          → SecurityConfig, JwtService, JwtAuthFilter
│   ├── excecao/            → exceções de negócio + handler global
│   ├── dto/                → PaginaResposta
│   └── util/               → SlugUtil
├── notificacao/            → EmailService, templates e NotificacaoService
├── autenticacao/           → cadastro, login, refresh, recuperação de senha
├── usuario/                → conta, endereços, gestão de usuários (admin)
├── origem/                 → regiões e fazendas (casa e parceiras)
├── cafe/                   → catálogo, notas sensoriais, cafés da casa e de parceiros, estoque
├── curadoria/              → curadoria mensal e café da semana
├── plano/                  → planos da assinatura (Descoberta, Ritual, Família)
├── assinatura/             → assinatura da curadoria e renovação mensal (dia 5)
├── caixa/                  → Monte sua caixa (2 a 6 pacotes, desconto progressivo)
├── presente/               → assinatura de presente (3, 6 ou 12 meses)
├── pedido/                 → pedidos, itens e comissão dos parceiros
└── pagamento/              → pagamento simulado + eventos de aprovado/recusado

Cada domínio: controller/ · service/ · repository/ · entidade/ · dto/ · mapper/
```

```
src/main/resources
├── application.yml              → configuração comum
├── application-dev.yml          → perfil dev (Aiven ou MySQL local)
├── application-docker.yml       → perfil docker (próxima etapa)
├── db/migration/                → scripts do Flyway (V1 estrutura, V2 dados iniciais, V3 compras)
└── emails/                      → templates HTML dos e-mails
```

---

## 🚀 Como rodar (IntelliJ + Aiven)

### 1. Banco no Aiven

1. No console do Aiven, abra o seu serviço **MySQL** e copie **Host**, **Port**, **User** e **Password** (aba *Overview*).
2. Pode usar o mesmo serviço que você já tinha. Vamos usar um **banco novo chamado `pingado`**, separado das tabelas antigas:
   - ou crie pela aba **Databases → Create database → `pingado`**;
   - ou deixe `createDatabaseIfNotExist=true` na URL (já está no `.env.example`) e a aplicação cria sozinha.

### 2. Arquivo `.env`

Copie `.env.example` para `.env` na raiz do projeto e preencha:

```properties
DB_URL=jdbc:mysql://SEU-HOST.aivencloud.com:SUA-PORTA/pingado?sslMode=REQUIRED&createDatabaseIfNotExist=true&serverTimezone=America/Sao_Paulo
DB_USUARIO=avnadmin
DB_SENHA=sua-senha
PINGADO_JWT_SEGREDO=um-segredo-com-mais-de-32-caracteres
```

A aplicação lê o `.env` automaticamente (`spring.config.import`), então **não precisa configurar variáveis no IntelliJ**.
O `.env` está no `.gitignore` e nunca vai para o GitHub.

### 3. Rodar

- Abra a pasta no IntelliJ (ele reconhece o `pom.xml` e baixa as dependências).
- Rode a classe `PingadoApplication`.
- Na primeira subida, o **Flyway** cria todas as tabelas e insere os dados iniciais, e a aplicação cria o **admin**.

### 4. Testar

- Swagger: **http://localhost:8080/swagger-ui.html**
- Faça login em `POST /api/v1/auth/login`, copie o `accessToken`, clique em **Authorize** e cole.

**Usuários de desenvolvimento**

| Perfil | E-mail | Senha |
|---|---|---|
| ADMIN | `admin@pingado.dev` | `Admin@123` (vem do `.env`) |
| PARCEIRO (Fazenda Santa Rita) | `santarita@pingado.dev` | `Parceiro@123` |
| CLIENTE | crie em `POST /api/v1/auth/cadastro` | — |

**Dados iniciais:** 7 regiões, 22 notas sensoriais, 5 fazendas (Santa Rita parceira + 4 da casa),
8 cafés (1 deles pendente de aprovação, para testar a fila do admin), curadorias de nov/2026 e dez/2026
e café da semana. As fotos apontam para `/images/cafes/...` e `/images/fazendas/...`: coloque as imagens
com esses nomes em `public/images` no front.

---

## 🔐 Autenticação (para o front)

1. `POST /api/v1/auth/login` (ou `/cadastro`) devolve:
   ```json
   {
     "accessToken": "eyJhbGciOi...",
     "refreshToken": "8f1c...e2a9",
     "tipo": "Bearer",
     "expiraEmSegundos": 3600,
     "usuario": { "id": 1, "nome": "Daniel", "email": "...", "perfil": "CLIENTE", "ativo": true }
   }
   ```
2. Envie `Authorization: Bearer <accessToken>` em toda chamada protegida.
3. Recebeu **401**? Chame `POST /api/v1/auth/refresh` com `{ "refreshToken": "..." }` e repita a chamada.
   O refresh token é **rotativo**: cada uso gera um novo e invalida o anterior.
4. Logout: `POST /api/v1/auth/logout` com o refresh token.

O payload do JWT traz `id`, `nome` e `perfil`, então o front consegue montar o menu sem chamar a API.

**Erros** sempre vêm no mesmo formato:
```json
{ "status": 400, "erro": "Bad Request", "mensagem": "Existem campos inválidos na requisição.",
  "caminho": "/api/v1/auth/cadastro", "campos": { "email": "E-mail inválido." } }
```

| Status | Quando |
|---|---|
| 400 | validação / parâmetro inválido |
| 401 | sem login, token expirado, senha errada |
| 403 | perfil sem permissão, conta desativada |
| 404 | recurso não existe (ou não é seu) |
| 409 | conflito (e-mail já cadastrado, nome repetido) |
| 422 | regra de negócio (ex.: parceria pendente, curadoria com 1 café) |

---

## 🧭 Endpoints das fases 1 e 2

Prefixo: `/api/v1`

**Autenticação (público)**
`POST /auth/cadastro` · `POST /auth/cadastro-parceiro` · `POST /auth/login` · `POST /auth/refresh` ·
`POST /auth/logout` · `POST /auth/esqueci-senha` · `POST /auth/redefinir-senha`

**Minha conta (logado)**
`GET|PUT /usuarios/me` · `PUT /usuarios/me/senha` ·
`GET|POST /usuarios/me/enderecos` · `PUT|DELETE /usuarios/me/enderecos/{id}` · `PATCH /usuarios/me/enderecos/{id}/principal`

**Catálogo e origem (público)**
`GET /cafes` (filtros: `busca, processo, torra, notas, regiaoId, fazendaId, tipo, precoMin, precoMax` + `page, size, sort`) ·
`GET /cafes/{slug}` · `GET /notas-sensoriais` · `GET /regioes` · `GET /regioes/{id}` · `GET /fazendas` · `GET /fazendas/{slug}` ·
`GET /curadorias` · `GET /curadorias/atual` · `GET /curadorias/{AAAA-MM}` · `GET /cafe-da-semana`

**Parceiro**
`GET|PUT /parceiro/fazenda` · `GET|POST /parceiro/cafes` · `GET|PUT /parceiro/cafes/{id}` · `POST /parceiro/cafes/{id}/enviar-analise`

**Admin**
- Usuários: `GET /admin/usuarios` · `PATCH /admin/usuarios/{id}/ativo`
- Origem: `POST|PUT|DELETE /admin/regioes` · `GET|POST /admin/fazendas` · `GET /admin/fazendas/pendentes` · `GET|PUT /admin/fazendas/{id}` · `PATCH /admin/fazendas/{id}/status`
- Cafés: `GET|POST /admin/cafes` · `GET /admin/cafes/pendentes` · `GET|PUT|DELETE /admin/cafes/{id}` · `PATCH /admin/cafes/{id}/reativar|aprovar|reprovar` · `POST /admin/notas-sensoriais`
- Curadoria: `GET|POST /admin/curadorias` · `GET|PUT|DELETE /admin/curadorias/{id}` · `PATCH /admin/curadorias/{id}/publicar` · `GET|POST /admin/cafe-da-semana`

A documentação completa, com exemplos, está no Swagger.

---

## 🛒 Fase 3 — as três formas de comprar

Todas as rotas de compra são do perfil **CLIENTE** (crie um em `POST /api/v1/auth/cadastro` e cadastre um endereço).

### Pagamento simulado (vale para tudo)
Caixa, assinatura e presente nascem com um pagamento **PENDENTE**. Para "pagar", chame
`POST /api/v1/pagamentos/{id}/simular` com `{ "resultado": "APROVADO" }` (ou `RECUSADO`).
O id vem em `pagamento.id` na resposta da compra. Internamente, o pagamento publica um **evento**
(`PagamentoAprovadoEvento`) que o pedido e o presente escutam — assim os domínios não dependem uns dos outros.

### 1. Assinatura da Curadoria
| Método | Rota | O que faz |
|---|---|---|
| GET | `/planos` | Planos (público): Descoberta 1 pacote R$ 59,90 · Ritual 2 pacotes R$ 109,90 · Família 4 pacotes R$ 199,90 |
| POST | `/assinaturas` | Assina: cria a assinatura e o 1º pedido com a curadoria vigente |
| GET | `/assinaturas/minhas` · `/assinaturas/{id}` | Minhas assinaturas (inclui as de presente) |
| PUT | `/assinaturas/{id}` | Muda plano, moagem ou endereço (vale na próxima renovação) |
| PATCH | `/assinaturas/{id}/pular-mes` · `/desfazer-pulo` | Pula a próxima entrega (até o dia 4) |
| PATCH | `/assinaturas/{id}/pausar` · `/reativar` | Pausa de 1 a 3 meses (volta sozinha) |
| PATCH | `/assinaturas/{id}/cancelar` | Cancela a partir do próximo ciclo |

**Renovação (dia 5):** uma rotina agendada roda todo dia 5 às 6h. Para cada assinatura vencida, ela
segue em pausa, pula o mês, encerra (presente que acabou) ou gera o pedido com os cafés da curadoria
do mês, cobrando no "cartão salvo" (simulado, aprovado). Sem curadoria publicada no mês, nada é
gerado e os admins recebem um alerta (RN17).

> 🧪 **Para testar sem esperar o dia 5:** publique a curadoria do mês e chame
> `POST /api/v1/admin/assinaturas/renovacao?data=2027-01-05` (a resposta mostra quantos pedidos foram gerados, pulados etc.).

### 2. Monte sua caixa
| Método | Rota | O que faz |
|---|---|---|
| GET | `/caixa` | Minha caixa com subtotal, desconto, frete e "faltam X pacotes para o próximo desconto" |
| POST | `/caixa/itens` | Coloca um café (mesmo café + mesma moagem soma) |
| PUT · DELETE | `/caixa/itens/{itemId}` | Muda quantidade/moagem ou tira o café |
| DELETE | `/caixa` | Esvazia |
| POST | `/caixa/fechar` | Fecha a caixa e gera o pedido aguardando pagamento |

Regras: de **2 a 6 pacotes**; desconto **5% (3), 10% (4), 15% (5 ou 6)**; frete **R$ 14,90**, grátis a partir de **R$ 150** (já com desconto).

### 3. Presente
| Método | Rota | O que faz |
|---|---|---|
| POST | `/presentes` | Compra 3, 6 ou 12 meses (12 meses com **10% de desconto**) |
| GET | `/presentes/enviados` | Presentes que eu dei |
| GET | `/presentes/resgate/{codigo}` | Página pública do presente (link do e-mail) |
| POST | `/presentes/resgate/{codigo}` | Resgata na conta logada: cria a assinatura de presente com o 1º pedido já pago |

O e-mail com o código (`PING-XXXX-XXXX`) só sai quando o pagamento é aprovado. O código vale 6 meses;
uma rotina diária expira os vencidos. A assinatura de presente não renova sozinha: no penúltimo mês o cliente recebe o convite para continuar.

### Pedidos
| Método | Rota | O que faz |
|---|---|---|
| GET | `/pedidos/meus` · `/pedidos/{id}` | Meus pedidos |
| PATCH | `/pedidos/{id}/cancelar` | Cancela enquanto aguarda pagamento |
| GET | `/admin/pedidos` · `/admin/pedidos/{id}` | Admin: lista com filtros de status/tipo |
| PATCH | `/admin/pedidos/{id}/status` | Admin: PAGO → EM_PREPARACAO → ENVIADO (com rastreio) → ENTREGUE, ou CANCELADO |

O estoque só baixa quando o pagamento é aprovado; cancelar um pedido pago devolve os pacotes.
Cada item guarda o preço e a divisão **comissão do Pingado × valor do parceiro** no momento da compra.

**Admin:** `GET|POST /admin/planos` · `PUT /admin/planos/{id}` · `GET /admin/assinaturas` · `POST /admin/assinaturas/renovacao`

---

## 📏 Regras de negócio implementadas

| Regra | Descrição |
|---|---|
| RN01 | Parceiro se cadastra junto com a fazenda; a parceria nasce **PENDENTE** e só com parceria **ATIVA** ele cadastra cafés |
| RN02 | Café de parceiro: RASCUNHO → PENDENTE_APROVACAO → APROVADO/REPROVADO. Só **aprovado + fazenda ativa** aparece no catálogo |
| RN03 | Parceiro muda preço, estoque e fotos livremente; mudar o que descreve o café devolve um café aprovado para análise |
| RN04 | Reprovação exige motivo e avisa o parceiro por e-mail |
| RN05 | Comissão padrão de 20% por fazenda parceira (configurável pelo admin; usada nos pedidos da fase 3) |
| RN07 | Uma curadoria por mês; para publicar, de 2 a 4 cafés visíveis; publicada não muda mais |
| — | Café da semana é editorial (não se compra), sempre começando na segunda-feira |
| — | Conta desativada ou troca de senha encerram todas as sessões (refresh tokens revogados) |
| — | "Esqueci a senha" não revela se o e-mail existe; link vale 1 hora e é de uso único |
| RN08 | Curadoria publicada → e-mail para todos os assinantes ativos (evento após o commit) |
| RN12–RN18 | Planos, renovação no dia 5, distribuição dos pacotes pela ordem da curadoria, pular/pausar, cancelar, alerta sem curadoria, assinatura sem frete |
| RN19–RN22 | Caixa de 2 a 6 pacotes, desconto progressivo, frete, estoque só baixa no pagamento |
| RN23–RN26 | Presente de 3/6/12 meses, código válido por 6 meses, resgate com login, não renova sozinho |
| RN27–RN29 | Fluxo de status do pedido, rastreio obrigatório no envio, pagamento simulado |

---

## ✉️ E-mails

Com `PINGADO_EMAIL_HABILITADO=false` (padrão), os e-mails aparecem só no **log**, incluindo as variáveis
(ex.: o link de redefinição de senha). Para enviar de verdade, configure o SMTP no `.env`.

Templates em `resources/emails` (14): `boas-vindas-cliente`, `boas-vindas-parceiro`, `parceria-aprovada`,
`recuperacao-senha`, `cafe-aprovado`, `cafe-reprovado`, `curadoria-publicada`, `pedido-confirmado`,
`pedido-enviado`, `pedido-entregue`, `alerta-sem-curadoria`, `presente-recebido`, `presente-resgatado`,
`presente-acabando`.

---

## 🧪 Testes

```bash
mvn test
```

Testes unitários das regras principais: `SlugUtilTest`, `CafeParceiroServiceTest` (RN01, RN03),
`CuradoriaServiceTest` (RN07, RN08), `CalculadoraCaixaTest` (RN19–RN21), `GeradorPedidoServiceTest` (RN14),
`RenovacaoUnitariaServiceTest` (RN15, RN26) e `StatusPedidoTest` (RN27).

---

## 🗄️ Banco de dados (Flyway)

- `V1__estrutura_inicial.sql`: tabelas das fases 1 e 2.
- `V2__dados_iniciais.sql`: dados fictícios para desenvolvimento.
- `V3__compras.sql`: planos, assinaturas, caixa, presentes, pedidos e pagamentos (+ os 3 planos iniciais).
- **Nunca edite um script que já rodou.** Mudanças novas entram como `V3__...`, `V4__...`.
- O Hibernate não cria tabelas (`ddl-auto: none`): o Flyway é a única fonte da verdade.
