package io.github.pvictor728.loja.comprador;

import java.math.BigDecimal;

public record CompradorResposta(String cpf, String nome, BigDecimal saldo) {

    static CompradorResposta de(Comprador comprador) {
        return new CompradorResposta(comprador.getCpf(), comprador.getNome(), comprador.getSaldo());
    }
}
