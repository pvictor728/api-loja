package io.github.pvictor728.loja.comprador;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

// Não valida os dígitos verificadores do CPF.
public record NovoComprador(
        @NotBlank @Pattern(regexp = NovoComprador.FORMATO_CPF, message = NovoComprador.MENSAGEM_CPF) String cpf,
        @NotBlank @Size(max = 120) String nome,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal saldo) {

    public static final String FORMATO_CPF = "[0-9]{11}";
    public static final String MENSAGEM_CPF = "use 11 números, sem pontuação";
}
