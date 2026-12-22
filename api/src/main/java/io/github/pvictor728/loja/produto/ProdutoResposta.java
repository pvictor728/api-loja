package io.github.pvictor728.loja.produto;

import io.github.pvictor728.loja.vendedor.Vendedor;
import java.math.BigDecimal;

public record ProdutoResposta(
        String codigo, String nome, BigDecimal preco, String cnpjVendedor, String nomeVendedor) {

    static ProdutoResposta de(Produto produto) {
        Vendedor vendedor = produto.getVendedor();
        return new ProdutoResposta(
                produto.getCodigo(),
                produto.getNome(),
                produto.getPreco(),
                vendedor == null ? null : vendedor.getCnpj(),
                vendedor == null ? null : vendedor.getNome());
    }
}
