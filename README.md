# Loja

[![CI](https://github.com/pvictor728/loja/actions/workflows/ci.yml/badge.svg)](https://github.com/pvictor728/loja/actions/workflows/ci.yml)

Loja com API REST e interface web. Projeto pessoal, evolução do
[Market-place](https://github.com/pvictor728/Market-place), que usava JavaFX e guardava os dados em memória.

| Pasta | Conteúdo | Tecnologias |
|---|---|---|
| [`api`](api/README.md) | API REST | Java 21, Spring Boot, PostgreSQL |
| [`web`](web/README.md) | Interface web | Angular 22, TypeScript |

## Como rodar

Requer Docker. Copie `.env.example` para `.env`, preencha os valores e rode:

```
docker compose up -d --build
```

- Interface: http://localhost:4200
- API: http://localhost:8080
- Documentação da API: http://localhost:8080/swagger-ui.html

Com `DEMO=true`, um banco vazio recebe produtos de exemplo e o usuário `cliente@loja.local`, com a senha de
`CLIENTE_SENHA`.

Para parar: `docker compose stop`. Os dados são mantidos.

## Desenvolvimento

Requer JDK 21, Node.js 24 e Docker para o banco.

```
docker compose stop api web
docker compose up -d banco
```

Depois, inicie a [API](api/README.md#desenvolvimento) e a [interface](web/README.md#desenvolvimento).
