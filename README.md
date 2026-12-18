# Spring Boot + PostgreSQL — Deploy em Nuvem

Projeto técnico de uma API REST com Spring Boot 4.2 e PostgreSQL 16, containerizada com Docker e publicada em uma VM Oracle Cloud. O domínio original é um sistema de rifas; os nomes de infraestrutura foram generalizados para facilitar o reuso em outros projetos.

> Antes de subir: copie `.env.example` para `.env` e preencha valores próprios. `.env` está no `.gitignore` e não deve ser versionado.

## Stack

| Camada | Tecnologia |
| --- | --- |
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2.0 (Web MVC, Data JPA, Validation) |
| Banco | PostgreSQL 16 Alpine |
| Build | Maven wrapper (`mvnw`) |
| Testes | JUnit 5 + H2 em modo PostgreSQL |
| Container | Docker + Docker Compose |
| Infra | Oracle Cloud, Ubuntu 24.04.5 LTS |
| Exposição | Cloudflare Tunnel para `localhost:3002` |
| CI | GitHub Actions |

## O que foi implementado

### Aplicação

- API REST pública para listar campanhas/números, reservar bilhetes e consultar ganhador.
- API REST administrativa protegida por header `x-admin-token` para confirmar/cancelar reservas, sortear e limpar sorteio.
- Regras de negócio em `RifaService`: bloqueio de números ocupados, encerramento de vendas após sorteio, sorteio apenas entre números pagos e persistência do resultado.
- Seed automático de duas campanhas com 50 números cada quando o banco está vazio.
- Tratamento padronizado de erros (`{"erro":"..."}`) via `ApiExceptionHandler`.
- Comparação de token em tempo constante (`MessageDigest.isEqual`) no interceptor administrativo.
- Testes automatizados com perfil H2 cobrindo seed, reserva duplicada, confirmação, sorteio e bloqueio de segundo sorteio.

### Dados

- `migration-postgres.sql` contém apenas a estrutura das tabelas (`rifas`, `numeros`, `sorteio_resultado`), sem registros pessoais.
- Chave composta em `numeros` (`rifa_id` + `numero`).
- `ddl-auto=update` e `initialization-fail-timeout=60000` para tolerar banco subindo depois da aplicação.

### Front-end

- Páginas estáticas servidas pelo Spring Boot: `/`, `/airfryer`, `/secador`, `/aquecedor` e `/admin`.
- Painel administrativo com login por token, estatísticas e ações de pagar/cancelar/sortear.

### DevOps

- `Dockerfile` multi-stage: build com Maven 3.9 + Temurin 21 e runtime só com JRE 21.
- `docker-compose.yml` com `postgres:16-alpine`, volume `pgdata`, healthcheck `pg_isready`, `depends_on: service_healthy`, `restart: unless-stopped` e limites de memória.
- PostgreSQL tunado para VM pequena (`shared_buffers=64MB`, `effective_cache_size=192MB`, `work_mem=4MB`, `max_connections=30`, `shm_size=64mb`).
- JVM tunada para container (`MaxRAMPercentage=70`, `UseSerialGC`, `Xss512k`).
- Nomes generalizados: serviço/container `spring-app` e banco `postgres-db`, com `DB_NAME` configurável.
- Senhas sem valores padrão no Compose: `DB_PASSWORD` e `ADMIN_PASSWORD` são obrigatórios via ambiente.

## Estrutura principal

```text
spring-boot-postgres-cloud-deploy/
├── .github/workflows/ci.yml
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── migration-postgres.sql
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/example/rifas/
    │   │   ├── config/     DataSeeder, WebConfig, AdminAuthInterceptor
    │   │   ├── domain/     entidades e enums
    │   │   ├── dto/        requests e responses
    │   │   ├── exception/  ApiException e ApiExceptionHandler
    │   │   ├── repository/ repositórios Spring Data JPA
    │   │   ├── service/    RifaService
    │   │   └── web/        controllers REST e de páginas
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    └── test/
        └── java/com/example/rifas/RifasApplicationTests.java
```

## Executando localmente

Linux/macOS:

```bash
cp .env.example .env
docker compose up -d --build
```

Windows (PowerShell):

```powershell
Copy-Item .env.example .env
docker compose up -d --build
```

Acesse `http://localhost:3002`.

Testes:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

## Variáveis de ambiente

| Variável | Uso | Observação |
| --- | --- | --- |
| `DB_NAME` | nome do banco | padrão genérico `appdb` |
| `DB_USER` | usuário do banco | padrão genérico `appuser` |
| `DB_PASSWORD` | senha do banco | obrigatório, sem padrão |
| `ADMIN_PASSWORD` | token do painel admin | obrigatório no Compose, sem padrão |
| `PORT` | porta da aplicação | padrão `3000`, publicada como `3002` no Compose |

## Endpoints

### Público

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/rifas` | lista campanhas |
| `GET` | `/api/numeros?rifa_id=1` | lista números e status |
| `POST` | `/api/reservar` | reserva bilhetes |
| `GET` | `/api/ganhador?rifa_id=1` | retorna ganhador ou `false` |

```bash
curl -X POST http://localhost:3002/api/reservar \
  -H 'Content-Type: application/json' \
  -d '{"rifa_id":1,"numeros":[10,11],"nome":"Usuario Exemplo","whatsapp":"11999999999"}'
```

### Administrativo

Todas exigem o header `x-admin-token`.

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/admin/reservas?rifa_id=1` | lista reservas e compras |
| `POST` | `/api/admin/confirmar` | marca como comprados |
| `POST` | `/api/admin/cancelar` | devolve para disponível |
| `POST` | `/api/admin/sortear` | sorteia entre números pagos |
| `POST` | `/api/admin/limpar-sorteio` | remove resultado anterior |

```bash
curl -X POST http://localhost:3002/api/admin/sortear \
  -H 'Content-Type: application/json' \
  -H 'x-admin-token: SEU_TOKEN' \
  -d '{"rifa_id":1}'
```

## Deploy em Oracle Cloud

Snapshot da VM em 18/12/2026:

```text
Servidor:  instance-20261201-1810
Sistema:   Ubuntu 24.04.5 LTS (kernel 7.0.0-1013-oracle)
Uptime:    2 semanas, 2 dias, 14 horas, 38 minutos
CPU:       29.7% (2 vCPUs)
Memória:   395MB / 952MB (41.5%)
Swap:      397MB / 2047MB (19.4%)
Disco (/): 8.5G / 45G (20%)
```

Acesso restrito e monitorado, uso exclusivo autorizado.

### Containers após aplicar o compose atualizado

```text
CONTAINER      STATUS                  PORTS
spring-app     Up (restartPolicy=always)  0.0.0.0:3002->3000/tcp
postgres-db    Up (healthy)               5432/tcp
```

Fluxo:

```text
Internet -> Cloudflare Tunnel -> localhost:3002 -> spring-app:3000 -> postgres-db:5432 -> volume pgdata
```

Práticas aplicadas na VM:

- build da imagem no próprio servidor a partir do `Dockerfile`;
- healthcheck do banco e inicialização controlada por `depends_on`;
- persistência em volume Docker `pgdata`;
- `restart: unless-stopped` nos dois serviços;
- limites de memória compatíveis com VM de aproximadamente 1 GB;
- JVM e PostgreSQL ajustados para ambiente com recursos limitados;
- acesso externo via túnel, sem depender de porta pública direta na aplicação.

### Segurança

- **fail2ban** implantado no servidor para bloquear IPs com tentativas de login SSH falhas repetidas.
- Painel administrativo protegido por token.
- Senhas apenas em `.env`, fora do repositório.
- Compose falha se `DB_PASSWORD` ou `ADMIN_PASSWORD` não estiverem definidos.

Verificação na VM:

```bash
sudo systemctl status fail2ban
sudo fail2ban-client status sshd
docker ps
docker logs -f spring-app
```

### Backup

```bash
docker exec -e PGPASSWORD="$DB_PASSWORD" postgres-db pg_dump -U "$DB_USER" -d "$DB_NAME" > backup.sql
```

## Redundância e failover

Itens planejados, ainda não implantados:

- [ ] segunda instância Oracle Cloud em região ou domínio de disponibilidade diferente;
- [ ] replicação PostgreSQL ou backup contínuo com WAL;
- [ ] health check externo via Cloudflare e failover de DNS;
- [ ] load balancer ou IP virtual para troca entre nós;
- [ ] runbook de failover com promoção de réplica e validação de `/api/rifas`;
- [ ] alertas e testes periódicos de recuperação.

## CI

O workflow `.github/workflows/ci.yml` roda em cada `push` e `pull request`:

- setup do Java 21 (Temurin) com cache Maven;
- `./mvnw -B test`;
- validação do `docker compose config` com variáveis fictícias.

## Comandos úteis

```bash
docker compose ps
docker compose logs -f
docker compose restart spring-app
docker compose down
docker compose up -d --build
curl http://localhost:3002/api/rifas
```
