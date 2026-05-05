# back-login
Projeto Backend Login

## Versionamento da API

A API utiliza versionamento por URL. A versão atual é exposta pelo prefixo `/api/v1`, definido nas anotações `@RequestMapping` dos controllers do pacote `com.inpro.users.controller.v1` para manter a versão explícita no contrato HTTP.

Os contratos públicos ficam separados por versão:

- controllers em `com.inpro.users.controller.v1`
- DTOs em `com.inpro.users.dto.v1`
- interfaces de serviço em `com.inpro.users.service.v1`

Novas versões devem ser criadas em pacotes paralelos, como `controller.v2`, `dto.v2` e `service.v2`, preservando os contratos anteriores.

Exemplos:

- `POST /api/v1/auth/login`
- `GET /api/v1/users?name=rose`

## Swagger/OpenAPI

A documentacao dos endpoints e gerada pelo Springdoc OpenAPI.

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Contrato OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Os controllers e DTOs da versao `v1` declaram exemplos de request e response para facilitar testes manuais e integracoes.

## Docker

Requisitos:

- Docker com Docker Compose v2
- PowerShell

Passos:

1. Crie o arquivo `.env` a partir de `.env.example`.
2. Altere `DB_PASSWORD` e revise as demais variaveis.
3. Suba a stack:

```powershell
.\scripts\start.ps1 -Build
```

4. Acesse a API em `http://localhost:8080/api/v1`.
5. Pare a stack:

```powershell
.\scripts\stop.ps1
```

Servicos criados:

- `app`: aplicacao Spring Boot usando o perfil `docker`
- `db`: PostgreSQL com volume persistente `postgres-data`

Validacoes uteis:

```powershell
docker compose --env-file .env config
mvn "-Dtest=DockerEnvironmentConfigurationTest" test
```
