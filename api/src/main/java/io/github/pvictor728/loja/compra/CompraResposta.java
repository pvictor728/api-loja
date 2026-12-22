package io.github.pvictor728.loja.compra;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CompraResposta(
        Long id,
        String cpfComprador,
        String nomeComprador,
        String cnpjVendedor,
        String nomeVendedor,
        FormaPagamento formaPagamento,
        StatusCompra status,
        BigDecimal valorProdutos,
        BigDecimal taxa,
        BigDecimal total,
        LocalDate vencimentoBoleto,
        Instant criadaEm,
        List<Item> itens) {

    public record Item(String codigoProduto, String nomeProduto, int quantidade, BigDecimal precoUnitario) {
    }

    static CompraResposta de(Compra compra) {
        List<Item> itens = compra.getItens().stream()
                .map(item -> new Item(
                        item.getProduto().getCodigo(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario()))
                .toList();
        return new CompraResposta(
                compra.getId(),
                compra.getComprador().getCpf(),
                compra.getComprador().getNome(),
                compra.getVendedor().getCnpj(),
                compra.getVendedor().getNome(),
                compra.getFormaPagamento(),
                compra.getStatus(),
                compra.getValorProdutos(),
                compra.getTaxa(),
                compra.getTotal(),
                compra.getVencimentoBoleto(),
                compra.getCriadaEm(),
                itens);
    }
}
