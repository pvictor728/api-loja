# api-loja

API REST de uma loja, com produtos, vendedores, compradores e compras. Projeto pessoal, evolução do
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
| GET | `/produtos?nome=cafe` | Lista os produtos; `nome` é opcional e filtra por parte do nome |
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
| GET | `/compradores` | Lista os compradores |
| GET | `/compradores/{cpf}` | Busca um comprador |
| GET | `/compradores/{cpf}/compras` | Lista as compras de um comprador |
| POST | `/compradores` | Cadastra um comprador |
| PUT | `/compradores/{cpf}` | Altera o nome |
| DELETE | `/compradores/{cpf}` | Remove um comprador |
| POST | `/compras` | Registra uma compra |
| GET | `/compras/{id}` | Busca uma compra |

O produto precisa de um vendedor já cadastrado. Exemplo de `POST /produtos`:

```json
{ "codigo": "CAFE-01", "nome": "Café 500 g", "preco": 18.90, "cnpjVendedor": "00000000000100" }
```

## Compras

Exemplo de `POST /compras`:

```json
{
  "cpfComprador": "00000000000",
  "cnpjVendedor": "00000000000100",
  "formaPagamento": "BOLETO",
  "vencimentoBoleto": "2030-01-31",
  "itens": [{ "codigoProduto": "CAFE-01", "quantidade": 2 }]
}
```

| Forma | Taxa | Status |
|---|---|---|
| `PIX` | sem taxa | `PAGA` |
| `BOLETO` | R$ 3,00 | `PAGA` |
| `DEBITO` | 2% | `PAGA` |
| `CREDITO` | 2% | `PENDENTE` |

A taxa é paga pelo comprador. Todos os itens devem ser do mesmo vendedor. O vencimento só é informado no
boleto. O pagamento é simulado com o saldo cadastrado; não há integração com banco. Compras no crédito não
movimentam saldo.
