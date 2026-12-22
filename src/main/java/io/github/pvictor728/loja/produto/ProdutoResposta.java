package io.github.pvictor728.loja.produto;

import java.math.BigDecimal;

public record ProdutoResposta(String codigo, String nome, BigDecimal preco) {

    static ProdutoResposta de(Produto produto) {
        return new ProdutoResposta(produto.getCodigo(), produto.getNome(), produto.getPreco());
    }
}
