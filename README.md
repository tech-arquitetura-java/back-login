# Tech Challenge - Arquitetura e Desenvolvimento Java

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

# Postman Collection

Este projeto possui uma Collection Postman para validação dos endpoints da API `Back Login`.

## Arquivos

Os arquivos ficam disponíveis na pasta sugerida:

```text
resources/postman/
├── back-login.postman_collection.json
└── local-back-login.postman_environment.json
```

## Collection

Nome:

```text
Back Login API
```

A Collection está organizada por domínio funcional:

```text
Back Login API
├── Auth
│   ├── Login válido
│   └── Login inválido
└── Users
    ├── Criar usuário
    ├── Buscar usuário por nome
    ├── Buscar usuário por ID
    ├── Atualizar usuário
    ├── Alterar própria senha
    └── Deletar usuário
```

Cada request possui:

- descrição funcional;
- payload de exemplo;
- exemplos de response de sucesso e erro;
- scripts básicos na aba `Tests`;
- uso de variáveis de ambiente.

## Environment

Nome:

```text
local-back-login
```

Variáveis:

| Variável   | Valor padrão                   | Descrição                              |
| ---------- | ------------------------------ | -------------------------------------- |
| `base_url` | `http://localhost:8080/api/v1` | URL base da API versionada             |
| `user_id`  | vazio                          | UUID salvo após criar usuário          |
| `token`    | vazio                          | Reservado para evolução futura com JWT |

## Como importar no Postman

1. Abrir o Postman.
2. Clicar em `Import`.
3. Selecionar `Files`.
4. Importar os arquivos:

```text
back-login.postman_collection.json
local-back-login.postman_environment.json
```

5. Selecionar o environment `local-back-login` no canto superior direito do Postman.

## Como usar

Antes de executar os testes, subir a aplicação localmente:

```powershell
.\scripts\start.ps1 -Build
```

Validar o Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

Executar as requests nesta ordem recomendada:

```text
1. Users > Criar usuário
2. Auth > Login válido
3. Users > Buscar usuário por nome
4. Users > Buscar usuário por ID
5. Users > Atualizar usuário
6. Users > Alterar própria senha
7. Users > Deletar usuário
```

A request `Criar usuário` salva automaticamente o `id` retornado na variável:

```text
user_id
```

Essa variável é reutilizada nas requests de busca por ID, atualização e exclusão.

## Observação sobre autenticação

No contrato atual, o endpoint:

```text
POST /api/v1/auth/login
```

retorna:

```json
{
  "message": "Login successful"
}
```

Ou seja, ainda não retorna token JWT.

A variável `token` já foi criada no Environment para permitir evolução futura da autenticação com Bearer Token.
