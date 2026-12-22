# api-loja

API REST de uma loja, com cadastro de produtos e vendedores. Projeto pessoal, evolução do
[Market-place](https://github.com/pvictor728/Market-place), que usava JavaFX e guardava os dados em
memória.

**Tecnologias:** Java 21, Spring Boot, PostgreSQL, Flyway, Docker, JUnit e Testcontainers.

## Como rodar

Requer JDK 21 e Docker. No Windows, use `.\mvnw.cmd` no lugar de `./mvnw`.

```
docker compose up -d
./mvnw spring-boot:run
```

A API fica em http://localhost:8080.

Testes (usam um banco temporário no Docker):

```
./mvnw test
```

## Rotas

| Método | Rota | Descrição |
|---|---|---|
| GET | `/produtos` | Lista os produtos |
| GET | `/produtos/{codigo}` | Busca um produto |
| POST | `/produtos` | Cadastra um produto |
| PUT | `/produtos/{codigo}` | Altera nome, preço e vendedor |
| DELETE | `/produtos/{codigo}` | Remove um produto |
| GET | `/vendedores` | Lista os vendedores |
| GET | `/vendedores/{cnpj}` | Busca um vendedor |
| GET | `/vendedores/{cnpj}/produtos` | Lista os produtos de um vendedor |
| POST | `/vendedores` | Cadastra um vendedor |
| PUT | `/vendedores/{cnpj}` | Altera o nome |
| DELETE | `/vendedores/{cnpj}` | Remove um vendedor sem produtos |

O produto precisa de um vendedor já cadastrado. Exemplo de `POST /produtos`:

```json
{ "codigo": "CAFE-01", "nome": "Café 500 g", "preco": 18.90, "cnpjVendedor": "00000000000100" }
```
