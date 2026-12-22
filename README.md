# API de loja

API REST para uma loja, feita com Java 21, Spring Boot e PostgreSQL. É a evolução do
[Market-place](https://github.com/pvictor728/Market-place), projeto da disciplina de Linguagem de
Programação II que guardava os dados em memória e tinha interface em JavaFX.

Projeto pessoal de estudo, em construção. Pronto até agora: cadastro de produtos e de vendedores.

## Como rodar

Você precisa do JDK 21 e do Docker.

```
docker compose up -d      # sobe o PostgreSQL
./mvnw spring-boot:run    # sobe a API em http://localhost:8080 (no Windows: .\mvnw.cmd)
```

Para rodar os testes, que criam um banco temporário no Docker: `./mvnw test`

## Rotas

| Método | Rota | O que faz |
|---|---|---|
| GET | `/produtos` | Lista os produtos |
| GET | `/produtos/{codigo}` | Busca um produto |
| POST | `/produtos` | Cadastra um produto |
| PUT | `/produtos/{codigo}` | Altera nome e preço |
| DELETE | `/produtos/{codigo}` | Remove um produto |
| GET | `/vendedores` | Lista os vendedores |
| GET | `/vendedores/{cnpj}` | Busca um vendedor |
| POST | `/vendedores` | Cadastra um vendedor |
| PUT | `/vendedores/{cnpj}` | Altera o nome |
| DELETE | `/vendedores/{cnpj}` | Remove um vendedor |

Exemplo de corpo para o POST de produtos:

```json
{ "codigo": "CAFE-01", "nome": "Café 500 g", "preco": 18.90 }
```
