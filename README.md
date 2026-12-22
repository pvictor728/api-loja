# Loja

Loja com API REST e interface web. Projeto pessoal, evolução do
[Market-place](https://github.com/pvictor728/Market-place), que usava JavaFX e guardava os dados em memória.

| Pasta | Conteúdo | Tecnologias |
|---|---|---|
| [`api`](api/README.md) | API REST e banco de dados | Java 21, Spring Boot, PostgreSQL, Docker |
| [`web`](web/README.md) | Interface web | Angular 22, TypeScript |

## Como rodar

Requer JDK 21, Docker e Node.js 24. No Windows, use `.\mvnw.cmd` no lugar de `./mvnw`.

Na primeira vez, copie `api/.env.example` para `api/.env` e preencha os valores.

API, em http://localhost:8080:

```
cd api
docker compose up -d
./mvnw spring-boot:run
```

Interface, em http://localhost:4200, em outro terminal:

```
cd web
npm install
npm start
```
