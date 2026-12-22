package io.github.pvictor728.loja.compra;

import io.github.pvictor728.loja.comprador.NovoComprador;
import io.github.pvictor728.loja.vendedor.NovoVendedor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

public record NovaCompra(
        @NotBlank @Pattern(regexp = NovoComprador.FORMATO_CPF, message = NovoComprador.MENSAGEM_CPF)
        String cpfComprador,
        @NotBlank @Pattern(regexp = NovoVendedor.FORMATO_CNPJ, message = NovoVendedor.MENSAGEM_CNPJ)
        String cnpjVendedor,
        @NotNull FormaPagamento formaPagamento,
        LocalDate vencimentoBoleto,
        @NotEmpty List<@NotNull @Valid Item> itens) {

    public record Item(@NotBlank String codigoProduto, @NotNull @Positive Integer quantidade) {
    }
}
