package io.github.pvictor728.loja.produto;

import io.github.pvictor728.loja.vendedor.NovoVendedor;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AtualizacaoProduto(
        @NotBlank @Size(max = 120) String nome,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal preco,
        @NotBlank @Pattern(regexp = NovoVendedor.FORMATO_CNPJ, message = NovoVendedor.MENSAGEM_CNPJ)
        String cnpjVendedor) {
}
