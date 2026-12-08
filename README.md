# Sistema de Cobranças PIX (ASAAS) — Projeto Final de DAC

Aluno: Washington Ferreira de Melo Júnior

Sistema com dois serviços integrados ao sandbox do ASAAS:

- **Charge Manager** (porta 8080): API REST, regras de negócio e persistência (PostgreSQL via JDBC).
- **Charge Proxy** (porta 8081): serviço SOAP (JAX-WS) que será o único a falar com o ASAAS.
- **Banco** PostgreSQL 15.

Os dois serviços seguem a arquitetura em 3 camadas: `api` → `business` → `infra`.

> **Equipe:** _(nomes e matrículas)_

## Estado atual: Iteração 1 (tag `i1`)

Os três módulos sobem via Docker Swarm e uma rota passa por todas as camadas até o banco.

```
curl ──HTTP──> Manager.api ──> Manager.business ──> Manager.infra ──JDBC──> PostgreSQL
                                                         └──SOAP──> Proxy.api ──> Proxy.business ──> Proxy.infra
```

## Pré-requisitos

- Docker 20.10+ (com Swarm). Não é necessário Java nem Maven na máquina: o build é feito dentro do Docker.
- Não usamos docker-compose.

## Como subir o ambiente

```bash
# 1. Ativar o Swarm (uma vez por máquina)
docker swarm init

# 2. Construir as 3 imagens (db, manager, proxy)
./build.sh
#   (ou manualmente:)
#   docker build -t dac-db:i1      ./db
#   docker build -t dac-manager:i1 ./charge-manager
#   docker build -t dac-proxy:i1   ./charge-proxy

# 3. Subir a stack
docker stack deploy -c stack.yml dac

# 4. Acompanhar (as 3 réplicas devem ficar 1/1)
docker service ls
docker service logs -f dac_manager
```

O Manager pode reiniciar 1 ou 2 vezes enquanto o banco inicializa; o Swarm o reinicia sozinho.

## Como testar a rota da I1

```bash
# Rota de teste: passa por api, business e infra do Manager,
# chama o Proxy por SOAP e consulta o PostgreSQL por JDBC
curl http://localhost:8080/api/teste

# Cadastro de cliente (f1): api -> business -> infra -> banco
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Silva","email":"maria@email.com","cpf":"52998224725"}'

# Listar / buscar
curl http://localhost:8080/api/clientes
curl http://localhost:8080/api/clientes/1

# WSDL do Proxy
curl "http://localhost:8081/services/chargeProxy?wsdl"

# Conferir direto no banco
docker exec -it $(docker ps -q -f name=dac_db) psql -U dac -d chargedb -c "select * from cliente;"
```

Erros esperados: CPF inválido → `400`; CPF repetido → `409`; Proxy fora do ar → `503`.

## Como derrubar

```bash
docker stack rm dac
docker volume rm dac_pgdata   # opcional: apaga os dados
```

## Estrutura

```
charge-manager/   api / business / infra (JDBC + transação explícita + cliente SOAP)
charge-proxy/     api (SOAP) / business / infra (gateway do ASAAS)
db/               Dockerfile do PostgreSQL
stack.yml         stack do Docker Swarm
charge-manager/src/main/resources/db/migration/V1__criar_tabelas.sql   esquema (Flyway)
```

## Decisões técnicas

- Spring Boot com Tomcat embarcado; SOAP com Apache CXF (implementação do JAX-WS).
- JDBC puro (`PreparedStatement`). `TransacaoJdbc` controla commit/rollback explicitamente (m2).
- O esquema é versionado pelo Flyway e aplicado automaticamente na subida do Manager (m7).
- Os dados ficam em volume Docker (`pgdata`).

## Próximas iterações

- **I2:** Proxy cria cobrança PIX no sandbox (OpenFeign) e recebe webhook com token Bearer.
- **I3:** regras de negócio, cancelamento, e-mail de status (Java Mail) e Observer.
