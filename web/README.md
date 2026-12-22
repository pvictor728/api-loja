# Interface web

Lista e busca de produtos da [Loja](https://github.com/pvictor728/loja), com dados da [API](../api/README.md).

**Tecnologias:** Angular 22, TypeScript, RxJS e Vitest.

## Como rodar

Requer Node.js 24 e a [API](../api/README.md#como-rodar) ligada em http://localhost:8080. Dentro de `web`:

```
npm install
npm start
```

A aplicação fica em http://localhost:4200. Em desenvolvimento, as chamadas a `/api` são repassadas para a API
(`proxy.conf.json`).

Testes:

```
npm test
```
