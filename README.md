# 🧺 Família Connect — Backend

> API REST para gerenciamento de doações de cestas básicas para famílias carentes.

---

## 📋 Sobre o Projeto

O **Família Connect** é um sistema desenvolvido para facilitar a gestão e distribuição de cestas básicas a famílias em situação de vulnerabilidade social. O backend fornece uma API REST completa para controlar cadastros de famílias, pessoas, funcionários, cargos, produtos, estoque e entregas, garantindo rastreabilidade e organização no processo de doação.

### Principais funcionalidades

- Cadastro e gerenciamento de **famílias** beneficiárias, com **pessoas** vinculadas (responsável e dependentes) e foto
- **Leitura de documentos via OCR** para pré-preencher o cadastro da família (serviço externo)
- **Carteirinha da família** gerada de forma **assíncrona** (RabbitMQ + Redis) e identificada por QR Code
- Gerenciamento de **funcionários** e **cargos**, com permissões por página e nível de acesso
- Cadastro de **produtos** e **categorias**, com **histórico mensal de estoque**
- Controle de **entregas** (unitárias e em lote), com validação de estoque e histórico
- Consulta de endereço por **CEP** (ViaCEP)
- **Métricas para o Grafana** (dashboard macro e micro) em endpoints protegidos por token
- Armazenamento de arquivos **local** ou em **Amazon S3**
- Autenticação e autorização via **JWT** (cookie HttpOnly)
- Documentação interativa da API com **Swagger / OpenAPI**

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Versão | Descrição |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 4.0.6 | Framework principal |
| Spring Data JPA | — | Persistência de dados |
| Spring Security | — | Autenticação e autorização (`@PreAuthorize`) |
| Spring Validation | — | Validação de dados |
| Spring Cloud OpenFeign | 2025.1.0 | Comunicação com serviços externos (OCR e ViaCEP) |
| Spring AMQP (RabbitMQ) | — | Mensageria do processamento das carteirinhas |
| Spring Data Redis | — | Ticket/status do processamento da carteirinha |
| Spring Boot Actuator | — | Health check |
| MySQL | 8+ | Banco de dados relacional |
| AWS SDK S3 | 2.27.21 | Armazenamento de arquivos no S3 (opcional) |
| JWT (jjwt) | 0.12.5 | Tokens de autenticação |
| MapStruct | 1.6.3 | Mapeamento entre entidades e DTOs |
| Lombok | 1.18.46 | Redução de boilerplate |
| SpringDoc OpenAPI | 2.8.6 | Documentação Swagger |
| Spring Dotenv | 4.0.0 | Leitura do arquivo `.env` |
| Docker | — | Containerização |
| Maven | — | Gerenciamento de dependências |

---

## 📁 Estrutura do Projeto

```
Familia-Connect-Back/
├── .github/
│   └── workflows/          # Pipeline de CI/CD
├── src/
│   ├── main/
│   │   ├── java/school/sptech/FamiliaConnect/
│   │   │   ├── application/
│   │   │   │   ├── ports/
│   │   │   │   │   ├── in/        # Interfaces (contratos) dos casos de uso
│   │   │   │   │   └── out/       # Portas de saída (ex.: envio de carteirinha, consulta de CEP)
│   │   │   │   └── service/       # Regras de negócio
│   │   │   ├── domain/
│   │   │   │   ├── entity/        # Entidades de domínio (inclui carteirinha/)
│   │   │   │   ├── enums/         # Enumerações (páginas, níveis de acesso, sexo, tipo de arquivo)
│   │   │   │   └── exception/     # Exceções de domínio
│   │   │   └── infraestructure/
│   │   │       ├── config/        # Security/JWT, CORS, RabbitMQ, Redis, S3
│   │   │       ├── consumer/      # Consumidor da fila de resposta das carteirinhas
│   │   │       ├── producer/      # Produtor de mensagens para a fila das carteirinhas
│   │   │       ├── persistence/
│   │   │       │   ├── impl/      # Storage de arquivos (local e S3)
│   │   │       │   └── repository/  # Repositórios JPA (e grafana/ com as consultas dos painéis)
│   │   │       └── web/
│   │   │           ├── adapter/     # Adaptadores (ViaCEP)
│   │   │           ├── client/      # Clients Feign (OCR e ViaCEP)
│   │   │           ├── controller/  # Endpoints REST
│   │   │           ├── dto/         # Objetos de transferência de dados
│   │   │           ├── handler/     # Tratamento global de exceções
│   │   │           └── mapper/      # Conversão entre entidades e DTOs
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/school/sptech/FamiliaConnect/service/  # Testes unitários dos services
├── Dockerfile
├── docker-compose.yml      # Hoje sobe apenas o Redis (o serviço do back está comentado)
└── pom.xml
```

> O projeto segue uma arquitetura em camadas inspirada em Clean Architecture/Ports & Adapters: `domain` (regras e entidades), `application` (casos de uso/serviços e portas) e `infraestructure` (web, persistência, mensageria e configurações).

---

## ⚙️ Pré-requisitos

Antes de iniciar, certifique-se de ter instalado:

- [Java 21+](https://adoptium.net/)
- [Maven 3.9+](https://maven.apache.org/) *(ou use o `mvnw` do projeto)*
- [MySQL 8+](https://dev.mysql.com/downloads/)
- [Redis 7+](https://redis.io/) *(o `docker-compose.yml` sobe um para desenvolvimento)*
- [RabbitMQ](https://www.rabbitmq.com/) *(necessário para a geração de carteirinhas)*
- [Docker](https://www.docker.com/) e [Docker Compose](https://docs.docker.com/compose/) *(para Redis e para execução via container)*

> **Importante:** o Redis e o RabbitMQ são dependências do cadastro de famílias com carteirinha. Sem eles, a criação e o acompanhamento de carteirinhas não funcionam.

---

## 🚀 Como Iniciar

### 1. Clone o repositório

```bash
git clone https://github.com/fsFernando072/Familia-Connect-Back.git
cd Familia-Connect-Back
```

### 2. Configure as variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto (ele é lido pelo `spring-dotenv`) com base no exemplo abaixo:

```env
# Banco de dados
DB_URL=jdbc:mysql://localhost:3306/familia_connect
DB_USERNAME=seu_usuario
DB_PASSWORD=sua_senha
DB_TYPE_DDL=update

# Autenticação JWT
JWT_SECRET=uma_chave_secreta_com_no_minimo_32_caracteres

# Serviço de OCR
URL_OCR_SERVICE=http://localhost:8000

# Token usado pelo Grafana para consultar as métricas (mesmo valor no Grafana)
GRAFANA_API_TOKEN=um_segredo_longo_e_aleatorio

# Opcionais (possuem valor padrão)
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=familiaconnect
RABBITMQ_PASSWORD=defina_uma_senha
APP_STORAGE_TYPE=local
APP_STORAGE_LOCAL_PATH=uploads
APP_STORAGE_S3_BUCKET=familia-connect-gold-bucket
APP_STORAGE_S3_REGION=us-east-1
URL_VIACEP_SERVICE=https://viacep.com.br
```

> ⚠️ **Nunca faça commit do `.env`** com credenciais reais. Ele deve ficar fora do versionamento.

#### 📌 Referência das variáveis

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `DB_URL` | ✅ Sim | — | URL de conexão JDBC com o banco MySQL |
| `DB_USERNAME` | ✅ Sim | — | Usuário do banco de dados |
| `DB_PASSWORD` | ✅ Sim | — | Senha do banco de dados |
| `DB_TYPE_DDL` | ✅ Sim | — | Estratégia do Hibernate para o schema: `create`, `create-drop`, `update` ou `validate` |
| `JWT_SECRET` | ✅ Sim | — | Chave secreta usada para assinar os tokens JWT (mínimo de 32 caracteres) |
| `URL_OCR_SERVICE` | ✅ Sim | — | URL do serviço externo de OCR consumido via Feign (inclua o `http://`) |
| `GRAFANA_API_TOKEN` | ❌ Não* | vazio | Segredo esperado no cabeçalho `X-Grafana-Token` pelos endpoints de métricas. *Se ficar vazio, esses endpoints respondem `401` sempre* |
| `CORS_ALLOWED_ORIGINS` | ❌ Não | `http://localhost:5173,http://localhost:3000` | Origens liberadas no CORS, separadas por vírgula (em produção, o endereço do front) |
| `RABBITMQ_HOST` | ❌ Não | `localhost` | Host do RabbitMQ |
| `RABBITMQ_PORT` | ❌ Não | `5672` | Porta do RabbitMQ |
| `RABBITMQ_USERNAME` | ❌ Não | `familiaconnect` | Usuário do RabbitMQ |
| `RABBITMQ_PASSWORD` | ❌ Não | (definida no `application.properties`) | Senha do RabbitMQ — **defina a sua em qualquer ambiente fora do local** |
| `APP_STORAGE_TYPE` | ❌ Não | `local` | Estratégia de armazenamento de arquivos: `local` ou `s3` |
| `APP_STORAGE_LOCAL_PATH` | ❌ Não | `uploads` | Diretório local usado quando `APP_STORAGE_TYPE=local` |
| `APP_STORAGE_S3_BUCKET` | ❌ Não | `familia-connect-gold-bucket` | Nome do bucket S3 usado quando `APP_STORAGE_TYPE=s3` |
| `APP_STORAGE_S3_REGION` | ❌ Não | `us-east-1` | Região da AWS do bucket S3 |
| `URL_VIACEP_SERVICE` | ❌ Não | `https://viacep.com.br` | URL base da API de CEP |

> **Redis:** o host e a porta estão fixos em `localhost:6379` no `application.properties` (`spring.data.redis.*`). Para usar outro Redis, ajuste esses valores.
>
> **Dica:** `DB_TYPE_DDL` pode ser `create`, `create-drop`, `update` ou `validate`. No primeiro uso, utilize `create` ou `update`.
>
> **S3:** com `APP_STORAGE_TYPE=s3`, as credenciais da AWS são resolvidas pela cadeia padrão do SDK (variáveis de ambiente, perfil ou role da instância).

---

### 🔌 Subindo as dependências (Redis e RabbitMQ)

O `docker-compose.yml` do repositório sobe apenas o **Redis**:

```bash
docker-compose up -d redis
```

O **RabbitMQ** precisa estar disponível em `RABBITMQ_HOST:RABBITMQ_PORT`. Exemplo local:

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 \
  -e RABBITMQ_DEFAULT_USER=familiaconnect \
  -e RABBITMQ_DEFAULT_PASS=sua_senha \
  rabbitmq:3-management
```

---

### ▶️ Opção A — Executar com Maven (local)

> Certifique-se de ter MySQL, Redis e RabbitMQ rodando e configurados.

```bash
./mvnw spring-boot:run
```

Ou no Windows:

```bash
mvnw.cmd spring-boot:run
```

---

### 🐳 Opção B — Executar com Docker

O bloco do serviço `back` no `docker-compose.yml` está **comentado**. Para rodar a API em container, descomente-o (ou use a imagem publicada) e informe as variáveis de ambiente:

```bash
docker build -t familia-connect-back .
docker run -p 8080:8080 --env-file .env familia-connect-back
```

> A aplicação estará disponível em: **http://localhost:8080/api**
>
> O `Dockerfile` já declara `DB_*`, `JWT_SECRET` e `URL_OCR_SERVICE`. As demais variáveis (`CORS_ALLOWED_ORIGINS`, `RABBITMQ_*`, `GRAFANA_API_TOKEN`, `APP_STORAGE_*`) devem ser passadas com `--env-file` ou `-e`. Dentro de um container, `localhost` aponta para o próprio container: use o host real do MySQL, RabbitMQ e Redis (lembrando que o host do Redis é fixo no `application.properties`).

---

### 🔨 Opção C — Gerar o JAR e executar manualmente

```bash
./mvnw clean package -DskipTests
java -jar target/FamiliaConnect-1.0.0.jar
```

---

## 📖 Documentação da API

Com a aplicação rodando, acesse a documentação interativa do Swagger:

```
http://localhost:8080/api/swagger-ui/index.html
```

Ou via OpenAPI JSON:

```
http://localhost:8080/api/v3/api-docs
```

> Todos os endpoints da aplicação (incluindo Swagger) são servidos sob o prefixo `/api`, definido por `spring.mvc.servlet.path` no `application.properties`.

### Principais recursos

| Recurso | Caminho base | Observações |
|---|---|---|
| Autenticação e sessão | `/funcionarios/login`, `/funcionarios/logout`, `/funcionarios/me` | `me` devolve o usuário logado e suas permissões |
| Funcionários | `/funcionarios` | CRUD (multipart, com foto) |
| Cargos | `/cargos` | CRUD com permissões por página |
| Famílias | `/familias` | CRUD (multipart, com foto), busca por CPF do responsável |
| Carteirinhas | `/familias/{id}/carteirinhas`, `/familias/carteirinhas/{idCarteirinha}`, `/familias/buscar-status-carteirinha/{correlationId}` | Criação assíncrona, consulta do status e busca da família pelo QR Code |
| Pessoas e endereços | `/pessoas`, `/enderecos` | Cadastro vinculado à família |
| Produtos e categorias | `/produtos`, `/categorias` | CRUD |
| Histórico de estoque | `/historico-estoque` | CRUD das entradas mensais de estoque |
| Entregas | `/entregas`, `/entregas/lote`, `/entregas/familias-pendentes`, `/entregas/historico` | Entrega unitária e em lote, com validação de estoque |
| OCR | `/ocr` | Extrai dados da família a partir de uma imagem |
| CEP, estados, profissões, grau de parentesco | `/cep/{cep}`, `/estados`, `/profissoes`, `/grau-parentescos` | Dados de apoio aos formulários |
| Arquivos | `/arquivos/{id}/visualizar` | Exibição das fotos |
| Métricas do Grafana | `/integracoes/grafana/paineis/{id}` | Protegido por `X-Grafana-Token` |

---

## 🔐 Autenticação e Autorização

A API utiliza **JWT (JSON Web Token)** com sessão stateless:

1. Faça login em `POST /api/funcionarios/login` (CPF e senha). O token é devolvido em um **cookie HttpOnly**.
2. Nas demais chamadas, o filtro lê o token do cookie. Como alternativa (Swagger, Postman, integração servidor a servidor), aceita o cabeçalho `Authorization: Bearer <token>`.
3. O token expira em 3600 segundos (`jwt.validity`).
4. `POST /api/funcionarios/logout` remove o cookie.

### Permissões por cargo

Cada **cargo** recebe um nível de acesso por **página** do sistema:

| Nível | Ações liberadas |
|---|---|
| `VISUALIZACAO` | listar |
| `LISTAS_CADASTROS` | listar, cadastrar, editar |
| `ADMINISTRADOR` | listar, cadastrar, editar, excluir |

Páginas: `FAMILIAS`, `FUNCIONARIOS`, `PRODUTOS`, `CARGOS`, `CATEGORIAS`, `HISTORICO_ENTREGAS`, `HISTORICO_ESTOQUE` e `DASHBOARD` (esta só controla a tela no front-end). Internamente, cada combinação vira *authorities* no formato `<acao>_<recurso>` (ex.: `listar_produtos`), usadas nos `@PreAuthorize` dos controllers. Qualquer cargo com ao menos uma página pode visualizar arquivos (fotos).

Rotas públicas: login, logout, Swagger/OpenAPI, `actuator` e as métricas do Grafana (estas validam o próprio token, ver abaixo).

---

## 🪪 Carteirinhas (processamento assíncrono)

A geração da carteirinha de cada família é feita por um serviço externo, que se comunica com o back por **RabbitMQ**; o status fica no **Redis**.

1. `POST /familias/{id}/carteirinhas/` (ou o cadastro da família) abre um **ticket** no Redis com status `PROCESSANDO` e devolve um `correlationId`.
2. O back publica os dados do responsável (nome, CPF, telefone e id da família) na exchange `familia.carteirinhas` (fila `queue.carteirinhas`), com o cabeçalho `correlationIdRedis`.
3. O processador gera a carteirinha e responde na fila `queue.resposta`.
4. O consumidor do back atualiza o ticket no Redis (que expira em 5 minutos).
5. O front consulta `GET /familias/buscar-status-carteirinha/{correlationId}` até o status mudar.
6. Na entrega, o QR Code da carteirinha é resolvido por `GET /familias/carteirinhas/{idCarteirinha}`, que devolve o id da família.

---

## 📊 Integração com o Grafana

Os dashboards do Grafana (repositório do front) usam o plugin Infinity para chamar `GET /api/integracoes/grafana/paineis/{id}`, que executa consultas SQL fixas no MySQL e devolve os dados do painel.

- Parâmetros opcionais: `from` e `to` (período) e `familiaId` (visão micro).
- O acesso exige o cabeçalho `X-Grafana-Token` igual a `GRAFANA_API_TOKEN` (comparação em tempo constante). **Se a variável não estiver definida, o endpoint sempre responde `401`.**
- O token protege apenas esse endpoint; o Grafana em si deve ficar acessível somente pela rede interna/pelo proxy do front.

---

## 🧪 Testes

Os testes unitários cobrem os principais services (famílias, funcionários, cargos e permissões, categorias, entregas, endereços, estados e OCR).

```bash
./mvnw test
```

---

## 🤝 Contribuindo

1. Faça um fork do projeto
2. Crie uma branch para sua feature: `git checkout -b feature/minha-feature`
3. Commit suas alterações: `git commit -m 'feat: adiciona minha feature'`
4. Push para a branch: `git push origin feature/minha-feature`
5. Abra um Pull Request

---

## 🤖 CI/CD

O workflow em `.github/workflows/pipeline.yml` roda no GitHub Actions:

- **CI** — a cada `push` ou `pull request` para `main`: sobe um serviço MySQL 8.0 no runner e executa `mvn clean test` com as credenciais do banco injetadas via secrets/vars do ambiente `development`.
- **CD** — disparado manualmente (`workflow_dispatch`, com a versão da imagem como parâmetro): após os testes passarem, builda a imagem Docker e publica no Docker Hub (`fsfernando072/familia-connect-back`), taggeada com a versão informada e também como `latest`.

> Requer os secrets `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DOCKERHUB_USERNAME` e `DOCKERHUB_TOKEN`, além da variável `DB_TYPE_DDL`, configurados no ambiente `development` do repositório.

---

## 📄 Licença

Este projeto está sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.