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

## Desenvolvimento

Requer Node.js 24 e a [API](../api/README.md#desenvolvimento) ligada.

```
npm install
npm start
```

A interface fica em http://localhost:4200. As chamadas a `/api` vão para a API pelo `proxy.conf.json`; no Docker,
pelo `nginx.conf`.

Testes:

```
npm test
```

Para comprar, é preciso um usuário de comprador, criado pelo administrador com `POST /usuarios`.
