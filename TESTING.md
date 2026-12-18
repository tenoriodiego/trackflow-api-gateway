# Testes — TrackFlow API Gateway

Rodar: `.\mvnw.cmd clean verify`

- `ApiGatewayApplicationTests` — contexto sobe.
- `GatewaySecurityTests` — rota pública liberada, protegida sem token
  401, token inválido 401, JWT HS256 válido passa da segurança,
  `/auth/api/auth/me` protegido.
- `GatewayCorsTests` — preflight OPTIONS aceito das origens do
  GitHub Pages e localhost, com `Access-Control-Allow-Origin`,
  headers `Authorization`/`Content-Type` e métodos configurados;
  origem não autorizada sem autorização CORS; rota protegida continua
  exigindo JWT mesmo com origem permitida.
