# TrackFlow API Gateway

Porta única de entrada da plataforma TrackFlow. Roteia as requisições
para os microsserviços, valida o JWT na borda e libera CORS para o
front-end.

## Rotas

| Prefixo | Serviço |
|---|---|
| `/auth/**` | Auth Service |
| `/order/**` | Order Service |
| `/delivery/**` | Delivery Service |

O prefixo é removido antes de repassar (`StripPrefix=1`). Exemplos:
`POST /auth/api/auth/login`, `GET /order/api/orders`,
`GET /delivery/api/v1/deliveries`.

Rotas públicas: cadastro, login e refresh do Auth, além de
`/actuator/health`. As demais exigem `Authorization: Bearer <token>`.

## Variáveis de ambiente

Veja `.env.example`: `AUTH_SERVICE_URL`, `ORDER_SERVICE_URL`,
`DELIVERY_SERVICE_URL` e `JWT_SECRET` (o mesmo segredo HS256 do Auth
Service).

## Stack

Java 21, Spring Boot 4.1.1, Spring Cloud Gateway (WebFlux),
Spring Security, OAuth2 Resource Server (JWT), Actuator.

## Portas locais

| Serviço | Porta local |
|---|---|
| API Gateway | 8080 |
| Auth Service | 8081 |
| Order Service | 8082 |
| Delivery Service | 8083 |

Em produção (Render), cada serviço usa a variável `PORT` da
plataforma e o Gateway aponta para as URLs públicas via
`AUTH_SERVICE_URL`, `ORDER_SERVICE_URL` e `DELIVERY_SERVICE_URL`.

## Swagger

A agregação do Swagger fica fora do escopo desta etapa. O Try it out
de cada serviço continua sendo feito direto na URL do serviço; via
Gateway, os prefixos externos (`/auth`, `/order`, `/delivery`)
precisam ser incluídos manualmente no caminho.

## CORS

Origens permitidas: `https://tenoriodiego.github.io` e
`http://localhost:5173`. Métodos: GET, POST, PUT, PATCH, DELETE e
OPTIONS. Headers permitidos declarados explicitamente:
`Authorization` e `Content-Type`. `allowCredentials` desligado, pois a
autenticação é por Bearer Token, não por cookies. Requisições
OPTIONS (preflight) não exigem JWT.
