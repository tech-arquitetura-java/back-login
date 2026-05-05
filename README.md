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
