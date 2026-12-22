# Interface web

Interface da [Loja](https://github.com/pvictor728/loja), com dados da [API](../api/README.md).

**Tecnologias:** Angular 22, TypeScript, RxJS e Vitest.

## Páginas

| Caminho | Descrição | Acesso |
|---|---|---|
| `/` | Lista e busca de produtos | público |
| `/entrar` | Login | público |
| `/comprar/:codigo` | Compra de um produto | comprador |
| `/minhas-compras` | Compras já feitas | comprador |

O token fica no `sessionStorage` e é enviado só para a API. A sessão dura até o token vencer (1 hora) ou a aba
ser fechada.

## Como rodar

Requer Node.js 24 e a [API](../api/README.md#como-rodar) ligada em http://localhost:8080. Dentro de `web`:

```
npm install
npm start
```

A aplicação fica em http://localhost:4200. Em desenvolvimento, as chamadas a `/api` são repassadas para a API
(`proxy.conf.json`).

Para comprar, é preciso ter um usuário de comprador, criado pelo administrador com `POST /usuarios`.

Testes:

```
npm test
```
