package io.github.pvictor728.loja.vendedor;

import java.math.BigDecimal;

public record VendedorResposta(String cnpj, String nome, BigDecimal saldo) {

    static VendedorResposta de(Vendedor vendedor) {
        return new VendedorResposta(vendedor.getCnpj(), vendedor.getNome(), vendedor.getSaldo());
    }
}
