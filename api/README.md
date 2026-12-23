# API

API REST da [Loja](https://github.com/pvictor728/loja), com produtos, vendedores, compradores e compras.

**Tecnologias:** Java 21, Spring Boot, Spring Security (JWT), PostgreSQL, Flyway, Docker, JUnit e
Testcontainers.

## Desenvolvimento

Requer JDK 21, o banco ligado e o `.env` preenchido ([README principal](../README.md)). No Windows, use
`.\mvnw.cmd` no lugar de `./mvnw`.

```
./mvnw spring-boot:run
```

A API fica em http://localhost:8080, e a documentação interativa em http://localhost:8080/swagger-ui.html. Para
testar as rotas protegidas, use o token de `POST /login` no botão Authorize.

Testes (usam um banco temporário no Docker):

```
./mvnw test
```

## Rotas

| Método | Rota | Descrição | Acesso |
|---|---|---|---|
| POST | `/login` | Devolve o token | público |
| POST | `/usuarios` | Cria o usuário de um comprador | admin |
| GET | `/usuarios/eu` | Dados de quem entrou; no comprador, inclui o saldo | qualquer usuário |
| GET | `/produtos?nome=cafe` | Lista os produtos; `nome` é opcional e filtra por parte do nome | público |
| GET | `/produtos/{codigo}` | Busca um produto | público |
| POST | `/produtos` | Cadastra um produto | admin |
| PUT | `/produtos/{codigo}` | Altera nome, preço e vendedor | admin |
| DELETE | `/produtos/{codigo}` | Remove um produto | admin |
| GET | `/vendedores` | Lista os vendedores | admin |
| GET | `/vendedores/{cnpj}` | Busca um vendedor | admin |
| GET | `/vendedores/{cnpj}/produtos` | Lista os produtos de um vendedor | público |
| POST | `/vendedores` | Cadastra um vendedor | admin |
| PUT | `/vendedores/{cnpj}` | Altera o nome | admin |
| DELETE | `/vendedores/{cnpj}` | Remove um vendedor sem produtos | admin |
| GET | `/compradores` | Lista os compradores | admin |
| GET | `/compradores/{cpf}` | Busca um comprador | próprio comprador ou admin |
| GET | `/compradores/{cpf}/compras` | Lista as compras de um comprador | próprio comprador ou admin |
| POST | `/compradores` | Cadastra um comprador | admin |
| PUT | `/compradores/{cpf}` | Altera o nome | admin |
| DELETE | `/compradores/{cpf}` | Remove um comprador | admin |
| POST | `/compras` | Registra uma compra | próprio comprador ou admin |
| GET | `/compras/{id}` | Busca uma compra | próprio comprador ou admin |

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

## Autenticação

`POST /login` devolve um token JWT, válido por 1 hora:

```json
{ "email": "cliente@exemplo.com", "senha": "..." }
```

Nas rotas protegidas, envie o token no cabeçalho `Authorization: Bearer <token>`. O administrador é criado na
primeira execução, com os dados do `.env`.
